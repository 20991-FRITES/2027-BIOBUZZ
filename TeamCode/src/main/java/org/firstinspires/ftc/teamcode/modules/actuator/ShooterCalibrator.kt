package org.firstinspires.ftc.teamcode.modules.actuator;

import static org.firstinspires.ftc.teamcode.config.ShooterConfig.CALIBRATION_SPEED_CHANGE_OFFSET;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import java.util.AbstractMap;
import java.util.HashMap;
import java.util.Map;
import org.firstinspires.ftc.teamcode.utils.TelemetryHandler;
import org.firstinspires.ftc.teamcode.utils.geometry.Angle;
import org.firstinspires.ftc.teamcode.utils.geometry.Distance;
import org.firstinspires.ftc.teamcode.utils.servo.GBStandardServo;

public class ShooterCalibrator extends Shooter {
    private final Map<Distance, AbstractMap.SimpleEntry<Double, Double>> savedCalibrationData =
        new HashMap<>();
    private Distance lastCalibratedDistance = null;

    public ShooterCalibrator(DcMotorEx motor, GBStandardServo hoodServo) {
        super(motor, hoodServo);
    }

    @Override
    public void update(Distance horizontalShootingDistance, Angle hoodTargetAngle) {
        setHoodTargetExitAngle(hoodTargetAngle);
    }

    public void speedup() { setTargetVelocity(targetVelocity() + CALIBRATION_SPEED_CHANGE_OFFSET); }

    public void fastSpeedup() {
        setTargetVelocity(targetVelocity() + 2 * CALIBRATION_SPEED_CHANGE_OFFSET);
    }

    public void slowdown() {
        setTargetVelocity(targetVelocity() - CALIBRATION_SPEED_CHANGE_OFFSET);
    }

    public void fastSlowdown() {
        setTargetVelocity(targetVelocity() - 2 * CALIBRATION_SPEED_CHANGE_OFFSET);
    }

    public void saveCurrentCalibrationData(Distance target2dDistance) {
        lastCalibratedDistance = target2dDistance;
        savedCalibrationData.put(
            target2dDistance, new AbstractMap.SimpleEntry<>(targetHoodPosition(), targetVelocity())
        );
    }

    public void clearLastCalibrationData() {
        if (lastCalibratedDistance != null) {
            savedCalibrationData.remove(lastCalibratedDistance);
            lastCalibratedDistance = null; // Reset tracker after clearing
        }
    }

    public void printCalibrationData() {
        TelemetryHandler.addLine("--- Saved Calibration Data ---");
        TelemetryHandler.addData("Values", savedCalibrationData.toString());
    }
}
