package org.firstinspires.ftc.teamcode.logic.position;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.gamepad1;
import static org.firstinspires.ftc.teamcode.config.OdometryConfig.ENCODER_X_DIRECTION;
import static org.firstinspires.ftc.teamcode.config.OdometryConfig.ENCODER_X_Y_OFFSET;
import static org.firstinspires.ftc.teamcode.config.OdometryConfig.ENCODER_Y_DIRECTION;
import static org.firstinspires.ftc.teamcode.config.OdometryConfig.ENCODER_Y_X_OFFSET;

import androidx.annotation.Nullable;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.teamcode.config.HardwareConfig;
import org.firstinspires.ftc.teamcode.modules.sensor.GamepadController;
import org.firstinspires.ftc.teamcode.modules.sensor.GoBildaPinpointDriver;
import org.firstinspires.ftc.teamcode.utils.geometry.Pose2D;
import org.firstinspires.ftc.teamcode.utils.mock.GoBildaPinpointDriverMock;

public final class OdometryHandler {
    public final GoBildaPinpointDriver driver;

    public OdometryHandler(HardwareMap hardwareMap, Pose2D initialPose, @Nullable Gamepad gamepad) {
        driver = hardwareMap.get(GoBildaPinpointDriver.class, HardwareConfig.ODOMETRY_POD_ID);

        if (driver instanceof GoBildaPinpointDriverMock) {
            assert gamepad != null;
            ((GoBildaPinpointDriverMock) driver).associateGamepad(gamepad);
        }

        driver.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        driver.setEncoderDirections(ENCODER_X_DIRECTION, ENCODER_Y_DIRECTION);

        driver.setOffsets(ENCODER_X_Y_OFFSET.toMillimeters(), ENCODER_Y_X_OFFSET.toMillimeters());

        setPose(initialPose);
        update();
    }

    /**
     * Returns the current pose estimate. NOTE: Does not update the pose estimate;
     * you must call update() to update the pose estimate.
     *
     * @return the current pose estimate
     */
    public Pose2D getPose() { return Pose2D.fromNavigationPose2D(driver.getPosition()); }

    /** Overrides the current pose estimate. */
    public void setPose(Pose2D pose) { driver.setPosition(pose.toNavigationPose2D()); }

    /** Updates the pose estimate. */
    public void update() { driver.update(); }
}
