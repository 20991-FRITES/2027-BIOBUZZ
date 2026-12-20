package org.firstinspires.ftc.teamcode.config;

import com.acmerobotics.dashboard.config.Config;
import org.firstinspires.ftc.teamcode.utils.geometry.Angle;
import org.firstinspires.ftc.teamcode.utils.geometry.Distance;

@Config
public class KalmanFilterConfig {
    public static Distance MODEL_VARIANCE_DIST = Distance.fromMillimeters(0.1);
    public static Angle MODEL_VARIANCE_ANGLE = Angle.fromDegrees(0.1);

    public static Distance CAMERA_VARIANCE_DIST = Distance.fromMillimeters(50);
    public static Angle CAMERA_VARIANCE_ANGLE = Angle.fromDegrees(5);
}
