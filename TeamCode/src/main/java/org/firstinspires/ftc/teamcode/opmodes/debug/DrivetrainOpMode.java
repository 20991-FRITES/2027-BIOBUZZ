package org.firstinspires.ftc.teamcode.opmodes.debug;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import org.firstinspires.ftc.teamcode.config.HardwareConfig;
import org.firstinspires.ftc.teamcode.logic.Movement;
import org.firstinspires.ftc.teamcode.logic.ShotCalculator;
import org.firstinspires.ftc.teamcode.logic.Team;
import org.firstinspires.ftc.teamcode.logic.field.PlayingField;
import org.firstinspires.ftc.teamcode.logic.position.OdometryHandler;
import org.firstinspires.ftc.teamcode.logic.position.RobotPosition;
import org.firstinspires.ftc.teamcode.opmodes.GroupConstants;
import org.firstinspires.ftc.teamcode.utils.TelemetryHandler;
import org.firstinspires.ftc.teamcode.utils.geometry.Angle;

@SuppressWarnings("unused")
@TeleOp(
    name = GroupConstants.TEST_MODES_GROUP + ": Drivetrain OpMode",
    group = GroupConstants.TEST_MODES_GROUP
)
public class DrivetrainOpMode extends LinearOpMode {
    private RobotPosition robotPosition;

    private ShotCalculator shotCalculator;
    private Movement move;
    private OdometryHandler odometryHandler;

    @Override
    public void runOpMode() {
        initialize();

        waitForStart();

        while (opModeIsActive()) {
            runStep();
        }
    }

    private void initialize() {
        TelemetryHandler.instantiate(telemetry);

        odometryHandler =
            new OdometryHandler(hardwareMap, PlayingField.startPose(Team.RED), gamepad1);

        robotPosition =
            RobotPosition.getInstance(hardwareMap, Team.RED, false, true, odometryHandler);
        shotCalculator = new ShotCalculator(robotPosition, Team.RED);

        DcMotor moveFL = hardwareMap.get(DcMotor.class, HardwareConfig.FRONT_LEFT_MOTOR_ID);
        DcMotor moveFR = hardwareMap.get(DcMotor.class, HardwareConfig.FRONT_RIGHT_MOTOR_ID);
        DcMotor moveBL = hardwareMap.get(DcMotor.class, HardwareConfig.BACK_LEFT_MOTOR_ID);
        DcMotor moveBR = hardwareMap.get(DcMotor.class, HardwareConfig.BACK_RIGHT_MOTOR_ID);

        move = new Movement(
            robotPosition,
            shotCalculator,
            Team.RED,
            moveFL,
            moveFR,
            moveBL,
            moveBR,
            Movement.MovementMode.FIELD_CENTRIC
        );
    }

    private void runStep() {
        robotPosition.updatePose(Angle.fromDegrees(0));
        shotCalculator.update();
        move.reloadPIDFCoefficients();
        TelemetryHandler.update();

        move.joystickTranslate(gamepad1, false);
        move.rotate(gamepad1, false);
        move.apply();

        TelemetryHandler.addData("Robot velocity", robotPosition.getPoseVelocity());
    }
}
