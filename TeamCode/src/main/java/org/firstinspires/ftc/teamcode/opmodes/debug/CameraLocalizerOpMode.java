package org.firstinspires.ftc.teamcode.opmodes.debug;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.logic.position.LimelightHandler;
import org.firstinspires.ftc.teamcode.logic.position.RobotPosition;
import org.firstinspires.ftc.teamcode.opmodes.GroupConstants;
import org.firstinspires.ftc.teamcode.utils.TelemetryHandler;
import org.firstinspires.ftc.teamcode.utils.geometry.Angle;
import org.firstinspires.ftc.teamcode.utils.geometry.Pose2D;

@SuppressWarnings("unused")
@TeleOp(
    name = GroupConstants.DEBUGGER_MODES_GROUP + ": Camera Localizer OpMode",
    group = GroupConstants.DEBUGGER_MODES_GROUP
)
@Config
public class CameraLocalizerOpMode extends LinearOpMode {
    private LimelightHandler limelightHandler;

    public CameraLocalizerOpMode() {}

    @Override
    public void runOpMode() {
        initialize();

        waitForStart();

        limelightHandler.start();

        while (opModeIsActive()) {
            if (limelightHandler.update()) {
                Pose2D pose = limelightHandler.getLastKnownPose();
                RobotPosition.renderFieldOverlayInDashboard(pose, Angle.fromDegrees(45));
                TelemetryHandler.addLine("--- Last Known Pose: ---");
                TelemetryHandler.addData("X (mm)", pose.getX(DistanceUnit.MM));
                TelemetryHandler.addData("Y (mm)", pose.getY(DistanceUnit.MM));
                TelemetryHandler.addData("Yaw (deg)", pose.getHeading(AngleUnit.DEGREES));
            }

            TelemetryHandler.update();
        }

        limelightHandler.stop();
    }

    private void initialize() {
        TelemetryHandler.instantiate(telemetry);
        limelightHandler = new LimelightHandler(hardwareMap);
    }
}
