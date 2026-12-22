package org.firstinspires.ftc.teamcode.modules.actuator;

import static org.firstinspires.ftc.teamcode.config.ShooterConfig.FLYWHEEL_ERROR_MARGIN;
import static org.firstinspires.ftc.teamcode.config.ShooterConfig.FLYWHEEL_MAX_VELOCITY;
import static org.firstinspires.ftc.teamcode.config.ShooterConfig.FLYWHEEL_PID;
import static org.firstinspires.ftc.teamcode.config.ShooterConfig.FLYWHEEL_STABLE_THRESHOLD;
import static org.firstinspires.ftc.teamcode.config.ShooterConfig.HOOD_ERROR_MARGIN;
import static org.firstinspires.ftc.teamcode.config.ShooterConfig.HOOD_MIN_ANGLE;
import static org.firstinspires.ftc.teamcode.config.ShooterConfig.HOOD_RESET_ANGLE;
import static org.firstinspires.ftc.teamcode.config.ShooterConfig.HOOD_RESET_POSITION;
import static org.firstinspires.ftc.teamcode.config.ShooterConfig.HOOD_SERVO_RANGE;
import static org.firstinspires.ftc.teamcode.config.ShooterConfig.SERVO_TO_HOOD_RATIO;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import java.util.HashMap;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.utils.TelemetryHandler;
import org.firstinspires.ftc.teamcode.utils.geometry.Angle;
import org.firstinspires.ftc.teamcode.utils.geometry.Distance;
import org.firstinspires.ftc.teamcode.utils.pidfl.PIDFLControllerMotor;
import org.firstinspires.ftc.teamcode.utils.servo.GBStandardServo;

public class Shooter implements RobotActuatorModule {
    private final DcMotorEx motor;
    private final GBStandardServo hoodServo;

    private final PIDFLControllerMotor motorPIDController;

    private double motorTargetVelocity;
    private double hoodTargetPosition = HOOD_RESET_POSITION;

    private boolean isRunning = false;

    public Shooter(DcMotorEx motor, GBStandardServo hoodServo) {
        this.motor = motor;
        this.hoodServo = hoodServo;

        // Without encoders is important to prevent the library from adding an extra
        // PID over ours
        this.motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        this.motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        this.motor.setDirection(DcMotorSimple.Direction.FORWARD);

        this.hoodServo.setDirection(Servo.Direction.FORWARD);

        this.motorPIDController =
            new PIDFLControllerMotor(motor, FLYWHEEL_MAX_VELOCITY, FLYWHEEL_PID);
    }

    @Override
    public void apply() {
        double motorVel = 0.0;
        double hoodPos = HOOD_RESET_POSITION;

        if (isRunning) {
            motorVel = motorTargetVelocity;
            hoodPos = hoodTargetPosition;
        }

        motor.setPower(motorPIDController.get(motorVel));
        hoodServo.setPosition(hoodPos);
        TelemetryHandler.addData("Shooter motor velocity/target", velocity() + "/" + motorVel);
        TelemetryHandler.addData(
            "Shooter hood position/target", hoodServo.getPosition() + "/" + hoodPos
        );
    }

    public void toggle() { isRunning = !isRunning; }

    public void on() { isRunning = true; }

    public void off() { isRunning = false; }

    protected void setTargetVelocity(double value) { motorTargetVelocity = value; }

    /** Sets the target position for the hood servo based on the desired exit angle. */
    protected void setHoodTargetExitAngle(Angle exitAngle) {
        if (exitAngle.toDegrees() > HOOD_RESET_ANGLE.toDegrees())
            exitAngle = HOOD_RESET_ANGLE;
        if (exitAngle.toDegrees() < HOOD_MIN_ANGLE.toDegrees())
            exitAngle = HOOD_MIN_ANGLE;

        TelemetryHandler.addData("Target hood angle", exitAngle);

        Angle delta = HOOD_RESET_ANGLE.subtract(exitAngle);
        Angle range = HOOD_SERVO_RANGE.multiply(SERVO_TO_HOOD_RATIO);
        double target = HOOD_RESET_POSITION - delta.ratio(range);
        if (target < 0 || target > 1)
            throw new IllegalArgumentException(
                "Illegal hood position: " + target + " for exit angle: " + exitAngle
            );

        hoodTargetPosition = target;
    }

    /// Update motor power using a value interpolated from target distance, and hood position to
    /// achieve a `hoodTargetAngle` ball exit angle.
    public void update(Distance horizontalShootingDistance, Angle hoodTargetAngle) {
        setTargetVelocity(computeVelocity(horizontalShootingDistance));
        setHoodTargetExitAngle(hoodTargetAngle);
    }

    protected double velocity() { return motor.getVelocity(); }

    protected double targetVelocity() { return motorTargetVelocity; }
    protected double targetHoodPosition() { return hoodTargetPosition; }

    public boolean isReadyToShoot() {
        // TODO: hoodServo.getPosition() is probably meaningless
        double hoodError = Math.abs(hoodServo.getPosition() - hoodTargetPosition);
        return isRunning
            & motorPIDController.isStableAtTarget(FLYWHEEL_ERROR_MARGIN, FLYWHEEL_STABLE_THRESHOLD)
            && hoodError <= HOOD_ERROR_MARGIN;
    }

    protected double computeVelocity(Distance horizontalShootingDistance) {
        // Calibrated from the following data in (shooting distance meters, motor
        // velocity): 1.345 -> 1240 1.826 -> 1360 2.640 -> 1490 3.181 -> 1580 3.886
        // -> 1710 Uses a quartic regression to interpolate between these values.

        double d = horizontalShootingDistance.getValue(DistanceUnit.METER);
        //        return -14.0845 * d * d * d * d
        //                + 167.08063 * d * d * d
        //                - 717.12718 * d * d
        //                + 1483.50937 * d
        //                + 181.54309;

        return -8.3333 * d * d + 237.5 * d + 833.333;

        // 1.179 m=0.7166650811379262=1100.0
    }

    @Override
    public HashMap<String, Object> getCurrentState() {
        HashMap<String, Object> state = new HashMap<>();
        state.put("motorTargetVelocity", motorTargetVelocity);
        state.put("hoodTargetPosition", hoodTargetPosition);
        state.put("isRunning", isRunning);
        return state;
    }
}
