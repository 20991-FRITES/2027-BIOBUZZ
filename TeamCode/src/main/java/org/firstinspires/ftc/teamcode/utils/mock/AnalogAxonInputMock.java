
package org.firstinspires.ftc.teamcode.utils.mock;

import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.AnalogInputController;
import com.qualcomm.robotcore.hardware.configuration.annotations.AnalogSensorType;
import com.qualcomm.robotcore.hardware.configuration.annotations.DeviceProperties;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.utils.TelemetryHandler;
import org.firstinspires.ftc.teamcode.utils.geometry.Angle;

import java.util.concurrent.ThreadLocalRandom;

@AnalogSensorType
@DeviceProperties(
        name = "Analog Axon Input Mock",
        xmlTag = "AnalogAxonInputMock"
)
public class AnalogAxonInputMock extends AnalogInput {

    // ============================================================
    // Mechanical specifications
    // ============================================================

    private static final double MAX_ROTATION_DEGREES = 350.0;

    private static final double MIN_POSITION = 0.0;
    private static final double MAX_POSITION = 1.0;

    // ============================================================
    // Analog encoder specifications
    // ============================================================

    private static final double MIN_VOLTAGE = 0.0;
    private static final double MAX_VOLTAGE = 3.3;

    // 12-bit absolute encoder
    private static final int ENCODER_RESOLUTION = 4096;

    // Small independent electrical measurement noise.
    // Does not affect physical shaft position.
    private static final double NOISE_AMPLITUDE = 0.001;

    // ============================================================
    // Servo specifications
    // ============================================================

    private static final double DEAD_BAND_US = 2.0;
    private static final double DEGREES_PER_US = 0.175;

    // Conservative effective acceleration.
    // This is a simulation assumption, not a measured specification.
    private static final double BASE_ACCELERATION = 250.0;

    // ============================================================
    // Manufacturer specifications
    // ============================================================

    private static final double[] VOLTAGES = {
            4.8, 6.0, 7.4, 8.4
    };

    // Seconds per 60 degrees
    private static final double[] SPEED_TIMES = {
            0.11, 0.09, 0.08, 0.07
    };

    // Stall torque in kg.cm
    private static final double[] STALL_TORQUES = {
            20.0, 25.0, 30.0, 33.0
    };

    // ============================================================
    // Simulation configuration
    // ============================================================

    // Servo supply voltage
    private volatile double supplyVoltage = 6.0;

    // External load torque in kg.cm.
    // Default: 3 kg.cm (3 kg at a 1 cm lever arm).
    private volatile double loadTorque = 1.0;

    // ============================================================
    // Physical state
    // ============================================================

    // Actual absolute shaft position.
    private double position = 0.5;

    // Actual shaft velocity in degrees per second.
    private double velocity = 0.0;

    // Requested target position.
    private double targetPosition = 0.5;

    private long lastUpdateTime = System.nanoTime();

    // ============================================================
    // Constructor
    // ============================================================

    public AnalogAxonInputMock(
            AnalogInputController controller,
            int channel
    ) {
        super(controller, channel);
    }

    // ============================================================
    // Configuration
    // ============================================================

    /**
     * Sets servo supply voltage.
     *
     * @param voltage voltage between 4.8V and 8.4V
     */
    public synchronized void setSupplyVoltage(double voltage) {

        supplyVoltage = clamp(voltage, 4.8, 8.4);
    }

    /**
     * Sets external mechanical load.
     *
     * @param torque load torque in kg.cm
     */
    public synchronized void setLoadTorque(double torque) {

        loadTorque = Math.max(0.0, torque);
    }

    // ============================================================
    // Position control
    // ============================================================

    /**
     * Sets target servo position.
     *
     * @param position normalized position from 0.0 to 1.0
     */
    public synchronized void setAxonPosition(double position) {

        updatePhysics();

        double requested = clamp(
                position,
                MIN_POSITION,
                MAX_POSITION
        );

        // Convert deadband from microseconds to normalized position.
        double deadbandPosition =
                DEAD_BAND_US * DEGREES_PER_US
                        / MAX_ROTATION_DEGREES;

        // Ignore small changes within the deadband.
        if (Math.abs(requested - this.position) > deadbandPosition) {
            targetPosition = requested;
        }
    }

    /**
     * Sets target servo position using an angle.
     *
     * 0 radians = center
     * -175 degrees = minimum
     * +175 degrees = maximum
     */
    public synchronized void setAxonPosition(Angle angle) {

        double degrees = angle.get(AngleUnit.DEGREES);

        double normalized =
                0.5 + degrees / MAX_ROTATION_DEGREES;

        setAxonPosition(normalized);
    }

    // ============================================================
    // Physics simulation
    // ============================================================

    /**
     * Updates simulated servo physics.
     *
     * The simulation uses elapsed real time, so movement is
     * independent of how frequently getVoltage() is called.
     *
     * Position is maintained as the actual physical shaft position.
     * Encoder measurements never modify this value.
     */
    private void updatePhysics() {

        long now = System.nanoTime();

        double dt = (now - lastUpdateTime) / 1_000_000_000.0;

        lastUpdateTime = now;

        if (dt <= 0.0) {
            return;
        }

        // Avoid excessively large integration steps.
        dt = Math.min(dt, 0.05);

        // --------------------------------------------------------
        // Calculate maximum speed
        // --------------------------------------------------------

        double maxSpeed = getMaxSpeedDegreesPerSecond();

        // --------------------------------------------------------
        // Calculate available acceleration
        // --------------------------------------------------------

        double stallTorque = interpolate(
                VOLTAGES,
                STALL_TORQUES,
                supplyVoltage
        );

        // Remaining torque after external load.
        double torqueFactor = clamp(
                1.0 - loadTorque / stallTorque,
                0.0,
                1.0
        );

        double maxAcceleration =
                BASE_ACCELERATION * torqueFactor;

        if (maxAcceleration <= 0.001) {

            velocity = 0.0;
            return;
        }

        // --------------------------------------------------------
        // Calculate target distance
        // --------------------------------------------------------

        double error =
                (targetPosition - position)
                        * MAX_ROTATION_DEGREES;

        // --------------------------------------------------------
        // Calculate braking velocity
        // --------------------------------------------------------

        // v² = 2ad
        double stoppingVelocity = Math.sqrt(
                2.0 * maxAcceleration * Math.abs(error)
        );

        double desiredVelocity =
                Math.signum(error)
                        * Math.min(maxSpeed, stoppingVelocity);

        // --------------------------------------------------------
        // Apply acceleration limits
        // --------------------------------------------------------

        double maxVelocityChange =
                maxAcceleration * dt;

        double velocityChange = clamp(
                desiredVelocity - velocity,
                -maxVelocityChange,
                maxVelocityChange
        );

        velocity += velocityChange;

        // --------------------------------------------------------
        // Integrate physical movement
        // --------------------------------------------------------

        double previousPosition = position;

        position +=
                velocity * dt / MAX_ROTATION_DEGREES;

        // Prevent target overshoot.
        if ((targetPosition - previousPosition)
                * (targetPosition - position) <= 0.0) {

            position = targetPosition;
            velocity = 0.0;
        }

        // --------------------------------------------------------
        // Mechanical end stops
        // --------------------------------------------------------

        if (position <= MIN_POSITION) {

            position = MIN_POSITION;
            velocity = Math.max(0.0, velocity);
        }

        if (position >= MAX_POSITION) {

            position = MAX_POSITION;
            velocity = Math.min(0.0, velocity);
        }
    }

    // ============================================================
    // Motor characteristics
    // ============================================================

    /**
     * Calculates maximum output speed based on supply voltage
     * and external mechanical load.
     */
    private double getMaxSpeedDegreesPerSecond() {

        double speedTime = interpolate(
                VOLTAGES,
                SPEED_TIMES,
                supplyVoltage
        );

        double stallTorque = interpolate(
                VOLTAGES,
                STALL_TORQUES,
                supplyVoltage
        );

        // Simplified linear torque-speed relationship.
        double loadRatio = clamp(
                loadTorque / stallTorque,
                0.0,
                1.0
        );

        double noLoadSpeed = 60.0 / speedTime;

        return noLoadSpeed * (1.0 - loadRatio);
    }

    /**
     * Linear interpolation between manufacturer specifications.
     */
    private static double interpolate(
            double[] x,
            double[] y,
            double value
    ) {

        if (value <= x[0]) {
            return y[0];
        }

        if (value >= x[x.length - 1]) {
            return y[y.length - 1];
        }

        for (int i = 0; i < x.length - 1; i++) {

            if (value >= x[i] && value <= x[i + 1]) {

                double t =
                        (value - x[i]) / (x[i + 1] - x[i]);

                return y[i] + t * (y[i + 1] - y[i]);
            }
        }

        return y[y.length - 1];
    }

    // ============================================================
    // Absolute encoder output
    // ============================================================

    /**
     * Returns absolute analog encoder voltage.
     *
     * The voltage is always derived directly from the actual
     * shaft position. Measurement noise never accumulates.
     */
    @Override
    public synchronized double getVoltage() {

        updatePhysics();

        // Convert absolute shaft position to voltage.
        double voltage =
                position * (MAX_VOLTAGE - MIN_VOLTAGE)
                        + MIN_VOLTAGE;

        // --------------------------------------------------------
        // Encoder quantization
        // --------------------------------------------------------

        double voltageStep =
                (MAX_VOLTAGE - MIN_VOLTAGE)
                        / (ENCODER_RESOLUTION - 1);

        voltage = Math.round(voltage / voltageStep)
                * voltageStep;

        // --------------------------------------------------------
        // Electrical measurement noise
        // --------------------------------------------------------

        voltage += ThreadLocalRandom.current().nextDouble(
                -NOISE_AMPLITUDE,
                NOISE_AMPLITUDE
        );

        voltage = clamp(
                voltage,
                MIN_VOLTAGE,
                MAX_VOLTAGE
        );

        // --------------------------------------------------------
        // Telemetry
        // --------------------------------------------------------

        TelemetryHandler.addData(
                "Axon Position",
                position
        );

        TelemetryHandler.addData(
                "Axon Target",
                targetPosition
        );

        TelemetryHandler.addData(
                "Axon Velocity (deg/s)",
                velocity
        );

        TelemetryHandler.addData(
                "Axon Max Speed (deg/s)",
                getMaxSpeedDegreesPerSecond()
        );

        TelemetryHandler.addData(
                "Axon Supply Voltage",
                supplyVoltage
        );

        TelemetryHandler.addData(
                "Axon Load (kg.cm)",
                loadTorque
        );

        TelemetryHandler.addData(
                "Axon Encoder Voltage",
                voltage
        );

        return voltage;
    }

    // ============================================================
    // AnalogInput implementation
    // ============================================================

    @Override
    public double getMaxVoltage() {
        return MAX_VOLTAGE;
    }

    // ============================================================
    // Utilities
    // ============================================================

    private static double clamp(
            double value,
            double min,
            double max
    ) {

        return Math.max(min, Math.min(max, value));
    }
}
