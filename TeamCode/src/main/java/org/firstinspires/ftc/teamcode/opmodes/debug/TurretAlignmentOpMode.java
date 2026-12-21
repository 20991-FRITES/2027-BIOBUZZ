package org.firstinspires.ftc.teamcode.opmodes.debug;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.teamcode.config.HardwareConfig;
import org.firstinspires.ftc.teamcode.modules.actuator.Turret;
import org.firstinspires.ftc.teamcode.modules.sensor.GamepadController;
import org.firstinspires.ftc.teamcode.opmodes.GroupConstants;
import org.firstinspires.ftc.teamcode.utils.TelemetryHandler;
import org.firstinspires.ftc.teamcode.utils.TimeHelpers;
import org.firstinspires.ftc.teamcode.utils.geometry.Angle;
import org.firstinspires.ftc.teamcode.utils.mock.AnalogAxonInputMock;
import org.firstinspires.ftc.teamcode.utils.mock.AxonMiniMock;
import org.firstinspires.ftc.teamcode.utils.servo.AxonMini;

@TeleOp(
    name = GroupConstants.CALIBRATION_MODES_GROUP + ": Turret Alignment OpMode",
    group = GroupConstants.CALIBRATION_MODES_GROUP
)
@Config
@SuppressWarnings("unused")
public class TurretAlignmentOpMode extends LinearOpMode {
    private Turret turret;

    private ElapsedTime runtime;
    private GamepadController gamepadController;
    private Angle homeAngle = Angle.fromDegrees(0);
    private Angle startEncoderAngle;
    private boolean alignmentConfirmed = false;
    private Angle turretOffset = Angle.fromDegrees(0);

    @Override
    public void runOpMode() {
        initialize();

        waitForStart();

        firstStep();

        double prevTime = TimeHelpers.getRuntime();

        while (opModeIsActive()) {
            double newTime = TimeHelpers.getRuntime();
            runStep(newTime - prevTime);
            prevTime = newTime;
        }
    }

    private void initialize() {
        TelemetryHandler.instantiate(telemetry);

        runtime = new ElapsedTime();
        gamepadController = new GamepadController(runtime, gamepad1);

        AxonMini turret1 = hardwareMap.get(AxonMini.class, HardwareConfig.TURRET_SERVO_1_ID);
        AxonMini turret2 = hardwareMap.get(AxonMini.class, HardwareConfig.TURRET_SERVO_2_ID);

        AnalogInput turretEncoder1 =
            hardwareMap.get(AnalogInput.class, HardwareConfig.TURRET_SERVO_1_ENCODER_ID);
        AnalogInput turretEncoder2 =
            hardwareMap.get(AnalogInput.class, HardwareConfig.TURRET_SERVO_2_ENCODER_ID);

        if (turretEncoder1 instanceof AnalogAxonInputMock && turret1 instanceof AxonMiniMock) {
            ((AxonMiniMock) turret1).associateMockEncoder((AnalogAxonInputMock) turretEncoder1);
            ((AxonMiniMock) turret2).associateMockEncoder((AnalogAxonInputMock) turretEncoder2);
        }

        turret = new Turret(turret1, turret2, turretEncoder1, turretEncoder2);

        TelemetryHandler.addLine("Caution: Running start will move the turret.");
        TelemetryHandler.update();
    }

    private Angle getPreciseTurretPosition(int readings) {
        double sinSum = 0;
        double cosSum = 0;

        // Circular avg
        for (int i = 0; i < readings; i++) {
            double radians = turret.getTurretCurrentAngle().toRadians();

            sinSum += Math.sin(radians);
            cosSum += Math.cos(radians);

            sleep(5);
        }

        double averageRadians = Math.atan2(sinSum, cosSum);

        return Angle.fromRadians(averageRadians);
    }

    private void firstStep() {
        TelemetryHandler.addLine("Homing turret...");
        TelemetryHandler.update();
        turret.setTargetDir(homeAngle);
        turret.apply();

        sleep(3000); // Wait for the turret to home

        turret.powerOffServos();

        startEncoderAngle = getPreciseTurretPosition(25);
        TelemetryHandler.clear();
        TelemetryHandler.update();
    }

    private void runStep(double deltaTime) {
        gamepadController.update();

        TelemetryHandler.addLine("Please move the turret by hand to the aligned home position.");
        TelemetryHandler.addLine("Press X when done");
        TelemetryHandler.addLine("====================");

        if (!alignmentConfirmed) {
            turretOffset = turret.getTurretCurrentAngle().subtract(startEncoderAngle);

            if (gamepadController.isPressed(GamepadController.Button.X)) {
                turretOffset = getPreciseTurretPosition(25).subtract(startEncoderAngle);

                alignmentConfirmed = true;
            }
        }

        TelemetryHandler.addData("Current offset (deg)", turretOffset.toDegrees());
        TelemetryHandler.addData("Alignment confirmed", alignmentConfirmed);

        TelemetryHandler.update();
    }
}
