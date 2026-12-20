package org.firstinspires.ftc.teamcode.config;

import com.acmerobotics.dashboard.config.Config;
import org.firstinspires.ftc.teamcode.utils.geometry.Angle;
import org.firstinspires.ftc.teamcode.utils.geometry.Distance;

@Config
public class LimelightConfig {
    public static Distance DISTANCE_STABILITY_THRESHOLD = Distance.fromCentimeters(15);
    public static Angle ANGLE_STABILITY_THRESHOLD = Angle.fromDegrees(5);
    public static int FRAMES_IN_A_ROW_THRESHOLD = 3;
}
