package org.firstinspires.ftc.teamcode.config;

import com.acmerobotics.dashboard.config.Config;
import org.firstinspires.ftc.teamcode.utils.geometry.Distance;
import org.firstinspires.ftc.teamcode.utils.geometry.Vector2D;

@Config
public class HardwareConfig {
    /**
     * WARNING - DO NOT EDIT THE LINES UP TO END GENERATED - YOUR CHANGES WILL BE OVERWRITTEN!
     * See hardware.gradle and templates/main_config.xml instead
     */
    // BEGIN GENERATED HARDWARE CONSTANTS
    public static final String FRONT_LEFT_MOTOR_ID = "front_left";
    public static final String FRONT_RIGHT_MOTOR_ID = "front_right";
    public static final String BACK_LEFT_MOTOR_ID = "back_left";
    public static final String BACK_RIGHT_MOTOR_ID = "back_right";
    public static final String SHOOTER_MOTOR_ID = "shooter";
    public static final String SHOOTER_HOOD_SERVO_ID = "hood";
    public static final String TRANSFER_MOTOR_ID = "transfer";
    public static final String INTAKE_MOTOR_1_ID = "intake_front";
    public static final String INTAKE_MOTOR_2_ID = "intake_back";
    public static final String INTAKE_FRONT_SERVO_ID = "intake_front_servo";
    public static final String INTAKE_BACK_SERVO_ID = "intake_back_servo";
    public static final String TURRET_SERVO_1_ID = "turret1";
    public static final String TURRET_SERVO_2_ID = "turret2";
    public static final String TURRET_SERVO_1_ENCODER_ID = "turret1_encoder";
    public static final String TURRET_SERVO_2_ENCODER_ID = "turret2_encoder";
    public static final String IMU_ID = "imu";
    public static final String ODOMETRY_POD_ID = "pinpoint";
    public static final String LIMELIGHT_CAMERA_ID = "limelight";
    // END GENERATED HARDWARE CONSTANTS

    /// Relative coordinates
    public static Vector2D ROBOT_SIZE =
        new Vector2D(Distance.fromMillimeters(393), Distance.fromMillimeters(396));
}
