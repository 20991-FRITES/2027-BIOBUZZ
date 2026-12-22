package org.firstinspires.ftc.teamcode.utils.geometry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.junit.jupiter.api.Test;

class Position2DTest {
    private static final double EPSILON = 1e-9;

    @Test
    void toStringUsesMetersAndThreeDecimalPlaces() {
        Position2D position = new Position2D(DistanceUnit.INCH, 12.0, 6.0);

        assertEquals("(Position2D) x=0.305 m, y=0.152 m", position.toString());
    }

    @Test
    void constructorsConvertAndRetainComponents() {
        Position2D fromUnit = new Position2D(DistanceUnit.CM, 100.0, 50.0);
        Position2D fromDistances =
            new Position2D(Distance.fromMeters(1.0), Distance.fromCentimeters(50.0));
        Position2D fromPose = new Position2D(new Pose2D(
            DistanceUnit.INCH,
            12.0,
            6.0,
            org.firstinspires.ftc.robotcore.external.navigation.AngleUnit.RADIANS,
            0.0
        ));

        assertEquals(100.0, fromUnit.getX(DistanceUnit.CM), EPSILON);
        assertEquals(1000.0, fromUnit.getX(DistanceUnit.MM), EPSILON);
        assertEquals(500.0, fromUnit.getY(DistanceUnit.MM), EPSILON);
        assertEquals(1000.0, fromDistances.getX(DistanceUnit.MM), EPSILON);
        assertEquals(500.0, fromDistances.getY(DistanceUnit.MM), EPSILON);
        assertEquals(304.8, fromPose.getX(DistanceUnit.MM), EPSILON);
        assertEquals(152.4, fromPose.getY(DistanceUnit.MM), EPSILON);
        assertEquals(0.0, new Position2D().getX(DistanceUnit.MM), EPSILON);
    }

    @Test
    void hasNaNDetectsEitherComponent() {
        assertFalse(new Position2D(DistanceUnit.MM, 1.0, 2.0).hasNaN());
        assertTrue(new Position2D(DistanceUnit.MM, Double.NaN, 2.0).hasNaN());
        assertTrue(new Position2D(DistanceUnit.MM, 1.0, Double.NaN).hasNaN());
    }

    @Test
    void addTranslatesAndSubtractCreatesDisplacement() {
        Position2D position = new Position2D(DistanceUnit.METER, 1.0, 2.0);
        Vector2D translation = new Vector2D(DistanceUnit.CM, 50.0, -25.0);

        Position2D translated = position.add(translation);
        assertEquals(1.5, translated.getX(DistanceUnit.METER), EPSILON);
        assertEquals(1.75, translated.getY(DistanceUnit.METER), EPSILON);

        Vector2D displacement = translated.subtract(position);
        assertEquals(0.5, displacement.getX(DistanceUnit.METER), EPSILON);
        assertEquals(-0.25, displacement.getY(DistanceUnit.METER), EPSILON);
    }

    @Test
    void rotateAroundOriginRotatesBothComponents() {
        Position2D position = new Position2D(DistanceUnit.METER, 1.0, 0.0);
        Position2D rotated = position.rotateAroundOrigin(Angle.fromDegrees(90.0));

        assertEquals(0.0, rotated.getX(DistanceUnit.METER), EPSILON);
        assertEquals(1.0, rotated.getY(DistanceUnit.METER), EPSILON);
    }

    @Test
    void distanceAndAngleToUseTheDisplacement() {
        Position2D origin = new Position2D();
        Position2D target = new Position2D(DistanceUnit.METER, 3.0, 4.0);

        assertEquals(5.0, origin.distanceTo(target).toMeters(), EPSILON);
        assertEquals(53.13010235415598, origin.angleTo(target).toDegrees(), EPSILON);
        assertEquals(-126.86989764584402, target.angleTo(origin).toDegrees(), EPSILON);
    }
}
