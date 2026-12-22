package org.firstinspires.ftc.teamcode.config;

import com.acmerobotics.dashboard.config.Config;
import org.firstinspires.ftc.teamcode.utils.geometry.Angle;

@Config
public class TurretConfig {
    /// One servo rotation yields SERVO_TO_TURRET_RATIO turret rotations.
    public static double SERVO_TO_TURRET_RATIO = 3.0 * 69.0 / 128.0;

    public static Angle SERVO_RANGE = Angle.fromDegrees(350.0); // Axon
    public static double DEFAULT_SERVO_POS = 0.5;
    public static Angle MAX_OVERFLOW = Angle.fromDegrees(
        10
    ); // Max overflow on each half, turret is able to turn in [180+x, -180-x] deg.
}
