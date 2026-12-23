package org.firstinspires.ftc.teamcode.logic.position;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.teamcode.config.HardwareConfig;
import org.firstinspires.ftc.teamcode.logic.Team;
import org.firstinspires.ftc.teamcode.logic.field.PlayingField;
import org.firstinspires.ftc.teamcode.utils.TelemetryHandler;
import org.firstinspires.ftc.teamcode.utils.TimeHelpers;
import org.firstinspires.ftc.teamcode.utils.geometry.Angle;
import org.firstinspires.ftc.teamcode.utils.geometry.Pose2D;
import org.firstinspires.ftc.teamcode.utils.geometry.Position2D;
import org.firstinspires.ftc.teamcode.utils.geometry.Transform2D;
import org.firstinspires.ftc.teamcode.utils.geometry.Vector2D;
import org.firstinspires.ftc.teamcode.utils.geometry.Velocity2D;

public class RobotPosition {
    private static RobotPosition instance;

    private final LimelightHandler limelightHandler;
    private final OdometryHandler odometryHandler;

    private final Team color;

    private final KalmanFilter kalmanFilter;

    private Pose2D pose;
    private Pose2D previousPose;
    private double poseTimeSec;
    private double previousPoseTimeSec;

    public static RobotPosition getInstance(
        HardwareMap hardwareMap,
        Team color,
        boolean useFarStartPose,
        boolean forceNewInstance,
        Gamepad gamepad
    ) {
        if (instance == null || forceNewInstance) {
            instance = new RobotPosition(hardwareMap, color, useFarStartPose, gamepad);
        }
        return instance;
    }

    private RobotPosition(
        HardwareMap hardwareMap, Team color, boolean useFarStartPose, Gamepad gamepad
    ) {
        this.color = color;

        if (useFarStartPose)
            pose = PlayingField.farStartPose(color);
        else
            pose = PlayingField.startPose(color);

        limelightHandler = new LimelightHandler(hardwareMap);
        odometryHandler = new OdometryHandler(hardwareMap, pose, gamepad);

        limelightHandler.start();

        this.kalmanFilter = new KalmanFilter(pose);

        TelemetryHandler.addData("Initialized RobotPosition", pose.toString());
        TelemetryHandler.update();
    }

    public void start() {
        limelightHandler.start();

        odometryHandler.setPose(pose);
        odometryHandler.update();
    }

    public void stop() { limelightHandler.stop(); }

    /**
     * Resets the robot pose to the starting position.
     */
    public void resetPose() {
        pose = PlayingField.startPose(color);
        previousPose = pose;
        odometryHandler.setPose(pose);
    }

    /**
     * Updates the robot pose. This MUST be called each step to ensure the
     * information is up-to-date.
     */
    public void updatePose(Angle turretOrientation) {
        previousPose = pose;
        previousPoseTimeSec = poseTimeSec;

        odometryHandler.update();
        boolean limelightHasNew = limelightHandler.update();

        Pose2D odometryPose = odometryHandler.getPose();
        if (odometryPose.hasNaN()) {
            TelemetryHandler.addLine("Computed pose has NaN values, using previous pose");
            odometryPose = previousPose;
        }
        Transform2D odometryDelta = odometryPose.subtract(pose);

        pose = kalmanFilter.predict(odometryDelta);
        poseTimeSec = TimeHelpers.getRuntime();

        if (limelightHasNew) {
            TelemetryHandler.addLine("Using pose from Limelight with Kalman filter");
            Pose2D limelightPose = limelightHandler.getLastKnownPose();
            pose = kalmanFilter.update(limelightPose);
            odometryHandler.setPose(pose);
        } else
            TelemetryHandler.addLine("Using pose from Odometry");

        TelemetryHandler.addData("Odometry displacement", odometryDelta.toString());
        TelemetryHandler.addData("Computed pose", pose.toString());
        renderFieldOverlayInDashboard(pose, turretOrientation);
    }

    /// Gets the current robot pose as a Pose2D
    public Pose2D getPose() { return pose; }

    /// Gets the current robot position as a Position2D
    public Position2D getPosition() { return pose.getPosition(); }

    /// Gets the current robot heading as an Angle
    public Angle getHeading() { return pose.getHeading(); }

    /// Gets the current robot velocity
    public Velocity2D getPoseVelocity() {
        double time = poseTimeSec - previousPoseTimeSec;
        return new Velocity2D(previousPose, pose, time);
    }

    /// Gets the current robot velocity as a Pedropathing Pose, in displacement /
    /// second
    public Pose getPedroPoseVelocity() {
        Pose pedroPose = pose.toPedropathingPose();
        Pose previousPedroPose = previousPose.toPedropathingPose();

        Pose displacement = pedroPose.minus(previousPedroPose);
        double time = poseTimeSec - previousPoseTimeSec;
        return displacement.scale(1 / time);
    }

    /// Gets the current velocity of a point relative to the robot
    public Velocity2D getPointVelocity(Vector2D relativePosition) {
        Position2D previousPointPos = previousPose.addRelative(relativePosition);
        Position2D currentPointPos = pose.addRelative(relativePosition);

        double time = poseTimeSec - previousPoseTimeSec;
        return new Velocity2D(previousPointPos, currentPointPos, time);
    }

    public LimelightHandler getLimelightHandler() { return limelightHandler; }

    public static void renderFieldOverlayInDashboard(Pose2D pose, Angle turretAngle) {
        TelemetryPacket packet = new TelemetryPacket();

        packet.fieldOverlay().drawImage("/images/field.png", 0, 0, 144, 144);

        // Robot position
        double robotX = pose.getY().toInches() - 72;
        double robotY = 72 - pose.getX().toInches();

        // Robot heading
        Angle heading = pose.getHeading().subtract(Angle.fromDegrees(90));

        // Robot dimensions
        double length = HardwareConfig.ROBOT_SIZE.getX().toInches();
        double width = HardwareConfig.ROBOT_SIZE.getY().toInches();

        // Draw rotated robot rectangle
        double halfLength = length / 2;
        double halfWidth = width / 2;

        double cos = heading.cos();
        double sin = heading.sin();

        // Robot corners relative to its center
        double[][] corners = {
            {-halfLength, -halfWidth},
            {halfLength, -halfWidth},
            {halfLength, halfWidth},
            {-halfLength, halfWidth}
        };

        // Rotate and translate corners
        double[][] rotatedCorners = new double[4][2];

        for (int i = 0; i < 4; i++) {
            double x = corners[i][0];
            double y = corners[i][1];

            rotatedCorners[i][0] = robotX + x * cos - y * sin;
            rotatedCorners[i][1] = robotY + x * sin + y * cos;
        }

        // Draw rectangle edges
        packet.fieldOverlay().setStroke("red").setStrokeWidth(2);

        for (int i = 0; i < 4; i++) {
            int next = (i + 1) % 4;

            packet.fieldOverlay().strokeLine(
                rotatedCorners[i][0],
                rotatedCorners[i][1],
                rotatedCorners[next][0],
                rotatedCorners[next][1]
            );
        }

        // Robot heading arrow
        double robotArrowLength = 12;

        double robotEndX = robotX + robotArrowLength * heading.cos();
        double robotEndY = robotY + robotArrowLength * heading.sin();

        packet.fieldOverlay().setStroke("green").setStrokeWidth(3).strokeLine(
            robotX, robotY, robotEndX, robotEndY
        );

        // Turret absolute heading
        Angle absoluteTurretHeading = heading.add(turretAngle);

        double turretEndX = robotX + 12 * absoluteTurretHeading.cos();
        double turretEndY = robotY + 12 * absoluteTurretHeading.sin();

        // Turret center
        packet.fieldOverlay().setStroke("blue").setStrokeWidth(2).strokeCircle(robotX, robotY, 2.5);

        // Turret heading arrow
        packet.fieldOverlay().setStroke("blue").setStrokeWidth(3).strokeLine(
            robotX, robotY, turretEndX, turretEndY
        );

        FtcDashboard.getInstance().sendTelemetryPacket(packet);
    }
}
