
package org.firstinspires.ftc.teamcode.utils.mock;

import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.AnalogInputController;
import com.qualcomm.robotcore.hardware.configuration.annotations.AnalogSensorType;
import com.qualcomm.robotcore.hardware.configuration.annotations.DeviceProperties;
import org.firstinspires.ftc.teamcode.utils.TelemetryHandler;
import org.firstinspires.ftc.teamcode.utils.geometry.Angle;

@AnalogSensorType
@DeviceProperties(name = "Analog Axon Input Mock", xmlTag = "AnalogAxonInputMock")
public class AnalogAxonInputMock extends AnalogInput {
    // Typical analog encoder voltage range.
    private static final double MIN_VOLTAGE = 0.0;
    private static final double MAX_VOLTAGE = 3.3;

    // Mechanical range of the simulated servo.
    private static final double MIN_POSITION = 0.0;
    private static final double MAX_POSITION = 1.0;

    // Small amount of electrical noise (volts).
    private static final double NOISE_AMPLITUDE = 0;

    // Current normalized servo position.
    private volatile double position = 0.5;

    public AnalogAxonInputMock(AnalogInputController controller, int channel) {
        super(controller, channel);
    }

    /**
     * Sets the servo position.
     *
     * @param position normalized position from 0.0 to 1.0
     */
    public void setAxonPosition(double position) {
        this.position = Math.clamp(position, MIN_POSITION, MAX_POSITION);
    }

    /**
     * Sets the servo position using an angle.
     *
     * The angle is interpreted as radians, with 0 radians
     * corresponding to the center of the servo's range.
     *
     * @param angle servo angle
     */
    public void setAxonPosition(Angle angle) {
        setAxonPosition(0.5 + angle.ratio(Angle.fromDegrees(360)));
    }

    @Override
    public double getVoltage() {
        // Convert normalized position to analog voltage.
        double voltage = MIN_VOLTAGE + position * (MAX_VOLTAGE - MIN_VOLTAGE);
        TelemetryHandler.addData("Requested Axon Position", position);
        TelemetryHandler.addData("Returned voltage", voltage);
        return voltage;

        // Add small electrical noise.
        //        double noise = NOISE_AMPLITUDE > 0 ? ThreadLocalRandom.current()
        //                .nextDouble(-NOISE_AMPLITUDE, NOISE_AMPLITUDE) : 0;
        //
        //        return clamp(
        //                voltage + noise,
        //                MIN_VOLTAGE,
        //                MAX_VOLTAGE
        //        );
    }

    @Override
    public double getMaxVoltage() {
        return MAX_VOLTAGE;
    }
}
