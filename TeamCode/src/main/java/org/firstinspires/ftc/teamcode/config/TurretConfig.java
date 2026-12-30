package org.firstinspires.ftc.teamcode.config;

import com.acmerobotics.dashboard.config.Config;

@Config
public class TurretConfig {
    /// One servo rotation yields SERVO_TO_TURRET_RATIO turret rotations.
    public static double SERVO_TO_TURRET_RATIO = 3.0 * 69.0 / 128.0;

    public static double DEFAULT_SERVO_POS = 0.5;
}
