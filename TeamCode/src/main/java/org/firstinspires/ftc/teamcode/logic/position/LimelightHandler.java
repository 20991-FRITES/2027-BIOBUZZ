package org.firstinspires.ftc.teamcode.logic.position;

import static org.firstinspires.ftc.teamcode.config.LimelightConfig.ANGLE_STABILITY_THRESHOLD;
import static org.firstinspires.ftc.teamcode.config.LimelightConfig.DISTANCE_STABILITY_THRESHOLD;
import static org.firstinspires.ftc.teamcode.config.LimelightConfig.FRAMES_IN_A_ROW_THRESHOLD;

import androidx.annotation.Nullable;
import com.acmerobotics.dashboard.FtcDashboard;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes.FiducialResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.teamcode.config.HardwareConfig;
import java.util.List;
import java.util.stream.Collectors;
import org.firstinspires.ftc.teamcode.logic.field.PlayingField;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.teamcode.utils.TelemetryHandler;
import org.firstinspires.ftc.teamcode.utils.geometry.Angle;
import org.firstinspires.ftc.teamcode.utils.geometry.Pose2D;
import org.firstinspires.ftc.teamcode.utils.geometry.Position2D;
import org.firstinspires.ftc.teamcode.utils.geometry.Vector2D;

public class LimelightHandler {
    private final FtcDashboard dashboard = FtcDashboard.getInstance();

    private final Limelight3A limelight;
    private int stableFramesCount = 0;

    private Pose2D lastRawPose = null;
    private double lastTimestamp = 0;

    private Pose2D lastKnownPose = null;

    public LimelightHandler(HardwareMap hardwareMap) {
        this.limelight = hardwareMap.get(Limelight3A.class, HardwareConfig.LIMELIGHT_CAMERA_ID);
    }

    public void start() {
        limelight.pipelineSwitch(0);
        limelight.start();
        dashboard.startCameraStream(limelight, 0);
    }

    public void stop() {
        limelight.stop();
        dashboard.stopCameraStream();
    }

    public Pose2D getLastKnownPose() { return lastKnownPose; }

    /// Retrieves the latest camera data and updates internal state.
    /// @return true if a new stable pose has been set, false otherwise.
    public boolean update() {
        @Nullable LLResult result = limelight.getLatestResult();

        if (result == null || !result.isValid()) {
            invalidFrame();
            return false;
        }

        if (result.getTimestamp() == lastTimestamp)
            return false;
        lastTimestamp = result.getTimestamp();

        List<FiducialResult> tags = result.getFiducialResults();

        Pose2D computedRawPose = computePose(tags);
        printDetectionInfo(computedRawPose, tags);

        if (computedRawPose == null || !PlayingField.isInField(computedRawPose.getPosition())) {
            invalidFrame();
            return false;
        }

        if (lastRawPose == null || isStableResult(computedRawPose))
            stableFramesCount++;
        else
            stableFramesCount = 1;
        lastRawPose = computedRawPose;

        if (stableFramesCount < FRAMES_IN_A_ROW_THRESHOLD)
            return false; // Result is unstable

        lastKnownPose = computedRawPose;
        return true;
    }

    @Nullable
    private Pose2D computePose(List<FiducialResult> tags) {
        Vector2D computedPos = new Vector2D();
        double sumSin = 0;
        double sumCos = 0;

        int tagCount = 0;
        for (FiducialResult tag : tags) {
            Pose3D rawPose = tag.getRobotPoseFieldSpace();

            if (Math.abs(rawPose.getOrientation().getPitch(AngleUnit.DEGREES)) > 5) {
                continue;
            }

            Pose2D pose = Pose2D.fromNavigationPose3D(rawPose);
            computedPos = computedPos.add(pose.getPosition().subtract(new Position2D()));
            double headingRad = pose.getHeading(AngleUnit.RADIANS);
            sumSin += Math.sin(headingRad);
            sumCos += Math.cos(headingRad);
            tagCount++;
        }

        if (tagCount == 0)
            return null;

        double avgHeadingRadians = Math.atan2(sumSin, sumCos);
        return new Pose2D(
            new Position2D().add(computedPos.scale(1.0 / tagCount)),
            Angle.fromRadians(avgHeadingRadians)
        );
    }

    private void printDetectionInfo(Pose2D pose, List<FiducialResult> tags) {
        TelemetryHandler.addData(
            "Detected Tag IDs",
            tags.stream().map(FiducialResult::getFiducialId).collect(Collectors.toList())
        );
        TelemetryHandler.addLine("Raw Limelight Pose: " + pose);
    }

    private void invalidFrame() {
        lastRawPose = null;
        stableFramesCount = 0;
        TelemetryHandler.addLine("Nothing detected");
    }

    private boolean isStableResult(Pose2D newPose) {
        return newPose.getPosition()
                   .distanceTo(lastRawPose.getPosition())
                   .leq(DISTANCE_STABILITY_THRESHOLD)
            && newPose.getHeading()
                   .subtract(lastRawPose.getHeading())
                   .normalize()
                   .abs()
                   .leq(ANGLE_STABILITY_THRESHOLD);
    }
}
