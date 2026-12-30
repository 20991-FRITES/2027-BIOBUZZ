package org.firstinspires.ftc.teamcode.logic.position

import com.qualcomm.robotcore.hardware.Gamepad
import com.qualcomm.robotcore.hardware.HardwareMap
import org.firstinspires.ftc.teamcode.config.HardwareConfig
import org.firstinspires.ftc.teamcode.config.OdometryConfig
import org.firstinspires.ftc.teamcode.modules.sensor.GoBildaPinpointDriver
import org.firstinspires.ftc.teamcode.utils.geometry.Pose2D
import org.firstinspires.ftc.teamcode.utils.mock.GoBildaPinpointDriverMock

class OdometryHandler(hardwareMap: HardwareMap, initialPose: Pose2D, gamepad: Gamepad?) {
    private val driver: GoBildaPinpointDriver =
        hardwareMap.get(
            GoBildaPinpointDriver::class.java,
            HardwareConfig.ODOMETRY_POD_ID,
        )

    /**
     * Current pose estimate.
     *
     * NOTE: Reading this does not update the estimate; call [update] first. Assigning a value
     * overrides the current pose estimate.
     */
    var pose: Pose2D
        get() = Pose2D.fromNavigationPose2D(driver.position)
        set(value) {
            driver.setPosition(value.toNavigationPose2D())
        }

    init {
        if (driver is GoBildaPinpointDriverMock) {
            checkNotNull(gamepad)
            driver.associateGamepad(gamepad)
        }

        driver.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD)
        driver.setEncoderDirections(
            OdometryConfig.ENCODER_X_DIRECTION,
            OdometryConfig.ENCODER_Y_DIRECTION,
        )

        driver.setOffsets(
            OdometryConfig.ENCODER_X_Y_OFFSET.toMillimeters(),
            OdometryConfig.ENCODER_Y_X_OFFSET.toMillimeters(),
        )

        pose = initialPose
        update()
    }

    /** Updates the pose estimate. */
    fun update() {
        driver.update()
    }
}
