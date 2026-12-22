package org.firstinspires.ftc.teamcode.utils.geometry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pedropathing.geometry.Pose;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Position;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import org.junit.jupiter.api.Test;

class Pose2DTest {
    private static final double EPSILON = 1e-9;

    @Test
    void toStringIncludesPositionAndNormalizedHeading() {
        Pose2D pose = new Pose2D(
            DistanceUnit.METER,
            1.0,
            2.0,
            AngleUnit.DEGREES,
            450.0
        );

        assertEquals(
            "(Pose2D) x=1.000 m, y=2.000 m, heading=90.00 DEGREES",
            pose.toString()
        );
    }

    @Test
    void constructorsExposePositionAndHeading() {
        Pose2D fromUnits = new Pose2D(DistanceUnit.INCH, 12.0, 6.0, AngleUnit.DEGREES, 90.0);
        Pose2D fromObjects = new Pose2D(Distance.fromInches(12.0), Distance.fromInches(6.0),
            Angle.fromDegrees(90.0));
        Pose2D fromPosition = new Pose2D(fromObjects.getPosition(), Angle.fromDegrees(45.0));

        assertEquals(12.0, fromUnits.getX(DistanceUnit.INCH), EPSILON);
        assertEquals(6.0, fromUnits.getY(DistanceUnit.INCH), EPSILON);
        assertEquals(90.0, fromUnits.getHeading(AngleUnit.DEGREES), EPSILON);
        assertEquals(304.8, fromObjects.getX(DistanceUnit.MM), EPSILON);
        assertEquals(152.4, fromObjects.getY(DistanceUnit.MM), EPSILON);
        assertEquals(304.8, fromPosition.getX(DistanceUnit.MM), EPSILON);
        assertEquals(152.4, fromPosition.getY(DistanceUnit.MM), EPSILON);
        assertEquals(45.0, fromPosition.getHeading(AngleUnit.DEGREES), EPSILON);
        assertEquals(0.0, new Pose2D().getX(DistanceUnit.MM), EPSILON);
    }

    @Test
    void hasNaNChecksPositionAndHeading() {
        assertFalse(new Pose2D(DistanceUnit.MM, 1.0, 2.0, AngleUnit.RADIANS, 0.0).hasNaN());
        assertTrue(new Pose2D(DistanceUnit.MM, Double.NaN, 2.0, AngleUnit.RADIANS, 0.0).hasNaN());
        assertTrue(new Pose2D(DistanceUnit.MM, 1.0, 2.0, AngleUnit.RADIANS, Double.NaN).hasNaN());
    }

    @Test
    void addVectorAngleAndTransform() {
        Pose2D pose = new Pose2D(DistanceUnit.METER, 1.0, 2.0, AngleUnit.RADIANS, 0.0);

        Pose2D translated = pose.add(new Vector2D(DistanceUnit.METER, 3.0, 4.0));
        assertEquals(4.0, translated.getX(DistanceUnit.METER), EPSILON);
        assertEquals(6.0, translated.getY(DistanceUnit.METER), EPSILON);
        assertEquals(0.0, translated.getHeading(AngleUnit.RADIANS), EPSILON);

        Pose2D rotated = pose.add(Angle.fromDegrees(90.0));
        assertEquals(1.0, rotated.getX(DistanceUnit.METER), EPSILON);
        assertEquals(2.0, rotated.getY(DistanceUnit.METER), EPSILON);
        assertEquals(90.0, rotated.getHeading(AngleUnit.DEGREES), EPSILON);

        Pose2D transformed = pose.add(new Transform2D(
            new Vector2D(DistanceUnit.METER, -1.0, 0.5),
            Angle.fromDegrees(-45.0)
        ));
        assertEquals(0.0, transformed.getX(DistanceUnit.METER), EPSILON);
        assertEquals(2.5, transformed.getY(DistanceUnit.METER), EPSILON);
        assertEquals(-45.0, transformed.getHeading(AngleUnit.DEGREES), EPSILON);
    }

    @Test
    void subtractPoseReturnsDisplacementTransform() {
        Pose2D first = new Pose2D(DistanceUnit.METER, 1.0, 2.0, AngleUnit.DEGREES, 30.0);
        Pose2D second = new Pose2D(DistanceUnit.METER, 4.0, 6.0, AngleUnit.DEGREES, 100.0);

        Transform2D difference = second.subtract(first);
        assertEquals(3.0, difference.getTranslation().getX(DistanceUnit.METER), EPSILON);
        assertEquals(4.0, difference.getTranslation().getY(DistanceUnit.METER), EPSILON);
        assertEquals(70.0, difference.getRotation().toUnnormalizedDegrees(), EPSILON);
    }

    @Test
    void addRelativeRotatesDisplacementIntoWorldCoordinates() {
        Pose2D pose = new Pose2D(DistanceUnit.METER, 1.0, 2.0, AngleUnit.DEGREES, 90.0);
        Position2D result = pose.addRelative(new Vector2D(DistanceUnit.METER, 1.0, 0.0));

        assertEquals(1.0, result.getX(DistanceUnit.METER), EPSILON);
        assertEquals(3.0, result.getY(DistanceUnit.METER), EPSILON);
    }

    @Test
    void pedropathingPoseConversionsRoundTrip() {
        Pose2D pose = new Pose2D(DistanceUnit.INCH, 12.0, 24.0, AngleUnit.RADIANS, Math.PI / 2.0);

        Pose pedro = pose.toPedropathingPose();
        assertEquals(12.0, pedro.getX(), EPSILON);
        assertEquals(24.0, pedro.getY(), EPSILON);
        assertEquals(Math.PI / 2.0, pedro.getHeading(), EPSILON);

        Pose2D converted = Pose2D.fromPedropathingPose(new Pose(12.0, 24.0, Math.PI / 2.0));
        assertEquals(12.0, converted.getX(DistanceUnit.INCH), EPSILON);
        assertEquals(24.0, converted.getY(DistanceUnit.INCH), EPSILON);
        assertEquals(90.0, converted.getHeading(AngleUnit.DEGREES), EPSILON);
    }

    @Test
    void navigationPoseConversionsRoundTrip() {
        Pose2D pose = new Pose2D(DistanceUnit.INCH, 92.0, 62.0, AngleUnit.RADIANS, -Math.PI / 2.0);

        org.firstinspires.ftc.robotcore.external.navigation.Pose2D nav = pose.toNavigationPose2D();
        assertEquals(10.0, nav.getX(DistanceUnit.INCH), EPSILON);
        assertEquals(20.0, nav.getY(DistanceUnit.INCH), EPSILON);
        assertEquals(0.0, nav.getHeading(AngleUnit.RADIANS), EPSILON);

        Pose2D converted = Pose2D.fromNavigationPose2D(nav);
        assertEquals(92.0, converted.getX(DistanceUnit.INCH), EPSILON);
        assertEquals(62.0, converted.getY(DistanceUnit.INCH), EPSILON);
        assertEquals(-90.0, converted.getHeading(AngleUnit.DEGREES), EPSILON);
    }

    @Test
    void navigationPose3DConvertsToPose2D() {
        Position position = new Position(DistanceUnit.INCH, 10.0, 20.0, 30.0, 0);
        YawPitchRollAngles orientation =
            new YawPitchRollAngles(AngleUnit.DEGREES, 90.0, 20.0, 10.0, 0);
        Pose3D pose3D = new Pose3D(position, orientation);

        Pose2D converted = Pose2D.fromNavigationPose3D(pose3D);
        assertEquals(92.0, converted.getX(DistanceUnit.INCH), EPSILON);
        assertEquals(62.0, converted.getY(DistanceUnit.INCH), EPSILON);
        assertEquals(0.0, converted.getHeading(AngleUnit.DEGREES), EPSILON);
    }
}
