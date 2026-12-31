package org.firstinspires.ftc.teamcode.logic.position

import com.acmerobotics.dashboard.FtcDashboard
import com.qualcomm.hardware.limelightvision.LLResultTypes.FiducialResult
import com.qualcomm.hardware.limelightvision.Limelight3A
import com.qualcomm.robotcore.hardware.HardwareMap
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit
import org.firstinspires.ftc.teamcode.config.FieldConfig
import org.firstinspires.ftc.teamcode.config.HardwareConfig
import org.firstinspires.ftc.teamcode.config.LimelightConfig
import org.firstinspires.ftc.teamcode.logic.field.PlayingField
import org.firstinspires.ftc.teamcode.utils.TelemetryHandler
import org.firstinspires.ftc.teamcode.utils.geometry.Angle
import org.firstinspires.ftc.teamcode.utils.geometry.Distance
import org.firstinspires.ftc.teamcode.utils.geometry.Pose2D
import org.firstinspires.ftc.teamcode.utils.geometry.Position2D
import org.firstinspires.ftc.teamcode.utils.geometry.Vector2D

class LimelightHandler(hardwareMap: HardwareMap) {
    private val dashboard: FtcDashboard = FtcDashboard.getInstance()

    private val limelight: Limelight3A =
        hardwareMap.get(
            Limelight3A::class.java,
            HardwareConfig.LIMELIGHT_CAMERA_ID,
        )
    private var stableFramesCount = 0

    private var lastRawPose: Pose2D? = null
    private var lastTimestamp = 0.0

    var lastKnownPose: Pose2D? = null
        private set

    fun start() {
        limelight.pipelineSwitch(0)
        limelight.start()
        dashboard.startCameraStream(limelight, 0.0)
    }

    fun stop() {
        limelight.stop()
        dashboard.stopCameraStream()
    }

    /**
     * Retrieves the latest camera data and updates internal state.
     *
     * @return true if a new stable pose has been set, false otherwise.
     */
    fun update(): Boolean {
        val result = limelight.latestResult

        if (result == null || !result.isValid()) {
            invalidFrame()
            return false
        }

        if (result.timestamp == lastTimestamp) return false
        lastTimestamp = result.timestamp

        val tags = result.fiducialResults

        val computedRawPose = computePose(tags)
        printDetectionInfo(computedRawPose, tags)

        if (computedRawPose == null || !PlayingField.isInField(computedRawPose.position)) {
            invalidFrame()
            return false
        }

        if (lastRawPose == null || isStableResult(computedRawPose)) stableFramesCount++
        else stableFramesCount = 1
        lastRawPose = computedRawPose

        if (stableFramesCount < LimelightConfig.FRAMES_IN_A_ROW_THRESHOLD)
            return false // Result is unstable

        lastKnownPose = computedRawPose
        return true
    }

    private fun computePose(tags: MutableList<FiducialResult>): Pose2D? {
        var computedPos = Vector2D()
        var sumSin = 0.0
        var sumCos = 0.0

        var tagCount = 0
        for (tag in tags) {
            val rawPose = tag.robotPoseFieldSpace
            val pose = Pose2D.fromNavigationPose3D(rawPose)

            // Rotate the pose to compensate if the tag is not straight
            val tagPitch = Angle.fromDegrees(rawPose.orientation.getPitch(AngleUnit.DEGREES))
            val pivotOffset = FieldConfig.FIELD_SIZE.halve()
            val zRel =
                Distance(rawPose.position.unit, rawPose.position.z)
                    .subtract(FieldConfig.GOAL_PIVOT_HEIGHT)
            val adjustedY =
                Position2D(
                        pose.y.subtract(pivotOffset),
                        zRel,
                    )
                    .rotateAroundOrigin(tagPitch.negate()) // origin is the pivot point
                    .x
                    .add(pivotOffset)
            val adjustedPos = Position2D(pose.x, adjustedY)
            computedPos = computedPos.add(adjustedPos.subtract(Position2D()))

            val headingRad = pose.getHeading(AngleUnit.RADIANS)
            sumSin += sin(headingRad)
            sumCos += cos(headingRad)
            tagCount++
        }

        if (tagCount == 0) return null

        val avgHeadingRadians = atan2(sumSin, sumCos)
        return Pose2D(
            Position2D().add(computedPos.scale(1.0 / tagCount)),
            Angle.fromRadians(avgHeadingRadians),
        )
    }

    private fun printDetectionInfo(pose: Pose2D?, tags: MutableList<FiducialResult>) {
        TelemetryHandler.addData("Detected Tag IDs", tags.map { it.fiducialId })
        TelemetryHandler.addLine("Raw Limelight Pose: $pose")
    }

    private fun invalidFrame() {
        lastRawPose = null
        stableFramesCount = 0
        TelemetryHandler.addLine("Nothing detected")
    }

    private fun isStableResult(newPose: Pose2D): Boolean {
        val prev = lastRawPose ?: return false

        return newPose.position
            .distanceTo(prev.position)
            .leq(LimelightConfig.DISTANCE_STABILITY_THRESHOLD) &&
            newPose.heading
                .subtract(prev.heading)
                .normalize()
                .abs()
                .leq(LimelightConfig.ANGLE_STABILITY_THRESHOLD)
    }
}
