package org.firstinspires.ftc.teamcode.config;

import com.acmerobotics.dashboard.config.Config;
import org.firstinspires.ftc.teamcode.modules.sensor.GoBildaPinpointDriver;
import org.firstinspires.ftc.teamcode.utils.geometry.Distance;

@Config
public class OdometryConfig {
    public static Distance ENCODER_X_Y_OFFSET = Distance.fromMillimeters(110.4);
    public static Distance ENCODER_Y_X_OFFSET = Distance.fromMillimeters(-87.1);

    public static GoBildaPinpointDriver.EncoderDirection ENCODER_X_DIRECTION =
        GoBildaPinpointDriver.EncoderDirection.FORWARD;
    public static GoBildaPinpointDriver.EncoderDirection ENCODER_Y_DIRECTION =
        GoBildaPinpointDriver.EncoderDirection.FORWARD;
}
