package org.firstinspires.ftc.teamcode.opmodes.debug;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.HardwareDevice;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ServoImplEx;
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
    name = GroupConstants.TEST_MODES_GROUP + ": Turret OpMode",
    group = GroupConstants.TEST_MODES_GROUP
)
@Config
@SuppressWarnings("unused")
public class TurretOpMode extends LinearOpMode {
    public static double REVOLUTIONS_PER_SECOND = 1.0;

    private Turret turret;

    private ElapsedTime runtime;
    private GamepadController gamepadController;

    private Angle turretAngle = Angle.fromDegrees(0);

    @Override
    public void runOpMode() {
        initialize();

        waitForStart();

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
    }

    private void runStep(double deltaTime) {
        gamepadController.update();

        double delta = gamepadController.gamepad.left_stick_x * REVOLUTIONS_PER_SECOND * deltaTime;
        turretAngle = turretAngle.add(Angle.fromDegrees(delta * 360));
        TelemetryHandler.addData("Turret physical target angle", turretAngle);

        turret.setTargetDir(turretAngle);
        turret.apply();

        TelemetryHandler.update();
    }
}
