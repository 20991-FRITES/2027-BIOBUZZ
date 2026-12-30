package org.firstinspires.ftc.teamcode.config;

import com.acmerobotics.dashboard.config.Config;
import org.firstinspires.ftc.teamcode.utils.geometry.Angle;
import org.firstinspires.ftc.teamcode.utils.geometry.Distance;
import org.firstinspires.ftc.teamcode.utils.geometry.Pose2D;
import org.firstinspires.ftc.teamcode.utils.geometry.Position2D;

@Config
public class FieldConfig {
    /* --- Dimensions --- */
    public static Distance FIELD_SIZE = Distance.fromInches(144);
    public static Distance TILE_SIZE = FIELD_SIZE.divide(6);

    /// Height of the center of the goal seen from the entry plane.
    public static Distance GOAL_ENTRY_HEIGHT = Distance.fromMillimeters(1359.0 + 307.0 / 2);
    /// Pose of the center of the goal seen from the entry plane. The heading is the orientation of
    /// the goal in the ground plane.
    public static Pose2D RED_FRONT_GOAL_ENTRY_POSE = new Pose2D(
        FIELD_SIZE.halve().subtract(Distance.fromMillimeters(647.5 / 2)),
        FIELD_SIZE.halve().subtract(Distance.fromMillimeters(1090.0 / 2 - 355.5 / 4)),
        Angle.fromDegrees(-90)
    );
    public static Angle GOAL_NORMAL_ANGLE = Angle.fromDegrees(30);
    public static Distance GOAL_PIVOT_HEIGHT = Distance.fromCentimeters(111.65);

    public static Pose2D RED_START_POSE = new Pose2D(
        TILE_SIZE.multiply(2).add(HardwareConfig.ROBOT_SIZE.getY().halve()),
        HardwareConfig.ROBOT_SIZE.getX().halve(),
        Angle.fromDegrees(90)
    );
    public static Pose2D RED_FAR_START_POSE = new Pose2D(); // TODO: NYI

    public static Position2D RED_SHOOT_POS_FRONT =
        new Position2D(TILE_SIZE.multiply(2.5), TILE_SIZE.multiply(0.5));
    public static Position2D RED_SHOOT_POS_BACK =
        new Position2D(TILE_SIZE.multiply(2.5), TILE_SIZE.multiply(5.25));

    public static Pose2D RED_AUTO_MODE_LEAVE_POSE = new Pose2D(); // TODO: NYI
    public static Pose2D RED_PARK_POSE = new Pose2D(); // TODO: NYI
}
