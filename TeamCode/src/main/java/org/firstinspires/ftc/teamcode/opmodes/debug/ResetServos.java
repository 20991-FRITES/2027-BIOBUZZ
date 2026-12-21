package org.firstinspires.ftc.teamcode.opmodes.debug;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.HardwareMap;
import java.util.function.BiFunction;
import org.firstinspires.ftc.teamcode.config.HardwareConfig;
import org.firstinspires.ftc.teamcode.config.ShooterConfig;
import org.firstinspires.ftc.teamcode.config.TurretConfig;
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
//        resetServo(
//            HardwareConfig.SHOOTER_HOOD_SERVO_ID,
//            GBStandardServo::new,
//            ShooterConfig.HOOD_RESET_POSITION
//        );

//        resetServo(HardwareConfig.TURRET_SERVO_1_ID, AxonMini::new, TurretConfig.DEFAULT_SERVO_POS);
//        resetServo(HardwareConfig.TURRET_SERVO_2_ID, AxonMini::new, TurretConfig.DEFAULT_SERVO_POS);
    }

    private void resetServo(
        String id, BiFunction<HardwareMap, String, ? extends ServoImplExEx> factory, double position
    ) {
        try {
            factory.apply(hardwareMap, id).setPosition(position);
        } catch (IllegalArgumentException e) {
            TelemetryHandler.addLine("Servo `" + id + "` was not found and could not be reset");
        }
    }

    @Override
    public void loop() {}
}
