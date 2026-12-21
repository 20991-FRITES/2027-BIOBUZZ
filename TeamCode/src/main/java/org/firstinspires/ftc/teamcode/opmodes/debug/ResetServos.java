package org.firstinspires.ftc.teamcode.opmodes.debug;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ServoImplEx;

import java.util.function.BiFunction;
import org.firstinspires.ftc.teamcode.config.HardwareConfig;
import org.firstinspires.ftc.teamcode.config.ShooterConfig;
import org.firstinspires.ftc.teamcode.config.TurretConfig;
import org.firstinspires.ftc.teamcode.modules.actuator.Turret;
import org.firstinspires.ftc.teamcode.opmodes.GroupConstants;
import org.firstinspires.ftc.teamcode.utils.TelemetryHandler;
import org.firstinspires.ftc.teamcode.utils.servo.AxonMini;
import org.firstinspires.ftc.teamcode.utils.servo.GBStandardServo;
import org.firstinspires.ftc.teamcode.utils.servo.ServoImplExEx;

@SuppressWarnings("unused")
@TeleOp(
    name = GroupConstants.CALIBRATION_MODES_GROUP + ": Reset Servos to Default pos",
    group = GroupConstants.CALIBRATION_MODES_GROUP
)
public class ResetServos extends OpMode {
    @Override
    public void init() {
        TelemetryHandler.instantiate(telemetry);
        TelemetryHandler.addLine("⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️");
        TelemetryHandler.addLine("⚠️⚠️⚠️⚠️⚠️⚠️ WARNING ⚠⚠️⚠️⚠️️⚠️⚠️");
        TelemetryHandler.addLine(
            "BEWARE - Pressing START will reset ALL servos to their default position. This can "
            + "BREAK servos if they are mounted incorrectly."
        );
        TelemetryHandler.addLine(
            "DO NOT RUN THIS unless the servo you wish to reset is DISENGAGED."
        );
        TelemetryHandler.addLine("⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️");
        TelemetryHandler.addLine("⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️⚠️");
        TelemetryHandler.update();
    }

    @Override
    public void start() {
        resetServo(GBStandardServo.class, HardwareConfig.SHOOTER_HOOD_SERVO_ID, ShooterConfig.HOOD_RESET_POSITION);
        resetServo(AxonMini.class, HardwareConfig.TURRET_SERVO_1_ID, TurretConfig.DEFAULT_SERVO_POS);
        resetServo(AxonMini.class, HardwareConfig.TURRET_SERVO_2_ID, TurretConfig.DEFAULT_SERVO_POS);
    }

    private void resetServo(
        Class<? extends Servo> c, String id, double pos
    ) {
        try {
            hardwareMap.get(c, id).setPosition(pos);
        } catch (IllegalArgumentException e) {
            TelemetryHandler.addLine("Servo `" + id + "` was not found and could not be reset");
        }
    }

    @Override
    public void loop() {}
}
