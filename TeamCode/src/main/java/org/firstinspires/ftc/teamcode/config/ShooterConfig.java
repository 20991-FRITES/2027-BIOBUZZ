package org.firstinspires.ftc.teamcode.config;

import com.acmerobotics.dashboard.config.Config;
import org.firstinspires.ftc.teamcode.utils.geometry.Angle;
import org.firstinspires.ftc.teamcode.utils.geometry.Distance;
import org.firstinspires.ftc.teamcode.utils.geometry.Vector2D;
import org.firstinspires.ftc.teamcode.utils.pidfl.PIDFLCoefficients;

@Config
public class ShooterConfig {
    public static PIDFLCoefficients FLYWHEEL_PID = new PIDFLCoefficients(0.015, 0, 0, 0.55, 0);
    public static double FLYWHEEL_ERROR_MARGIN = 15.0;
    public static double FLYWHEEL_STABLE_THRESHOLD = 20.0;
    public static double FLYWHEEL_MAX_VELOCITY = 2450.0;

    public static double SERVO_TO_HOOD_RATIO = 21.0 / 140.0;
    public static Angle HOOD_SERVO_RANGE =
        Angle.fromDegrees(270); // TODO: change to 300° when full range servo

    public static double HOOD_RESET_POSITION = 1.0;
    public static Angle HOOD_RESET_ANGLE = Angle.fromDegrees(80.67);
    public static Angle HOOD_MIN_ANGLE = Angle.fromDegrees(56.99);
    public static Angle HOOD_DEFAULT_ANGLE = Angle.fromDegrees(70);
    public static double HOOD_ERROR_MARGIN = 0.01;

    public static Distance SHOOTER_TOP_HEIGHT = Distance.fromCentimeters(30);
    public static Vector2D SHOOTER_RELATIVE_POSITION =
        new Vector2D(Distance.fromCentimeters(0.0), Distance.fromCentimeters(2.3));

    public static double CALIBRATION_SPEED_CHANGE_OFFSET = 25.0;
}
