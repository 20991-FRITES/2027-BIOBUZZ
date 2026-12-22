package org.firstinspires.ftc.teamcode.utils.geometry;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.junit.jupiter.api.Test;

class Vector2DTest {
    private static final double EPSILON = 1e-9;

    @Test
    void constructorsAndComponentConversions() {
        Vector2D fromUnit = new Vector2D(DistanceUnit.CM, 100.0, 50.0);
        Vector2D fromDistances =
            new Vector2D(Distance.fromMeters(1.0), Distance.fromCentimeters(50.0));
        Vector2D fromPolar = new Vector2D(Distance.fromMeters(1.0), Angle.fromDegrees(90.0));

        assertEquals(100.0, fromUnit.getX(DistanceUnit.CM), EPSILON);
        assertEquals(1000.0, fromUnit.getX(DistanceUnit.MM), EPSILON);
        assertEquals(500.0, fromUnit.getY(DistanceUnit.MM), EPSILON);
        assertEquals(1000.0, fromDistances.getX(DistanceUnit.MM), EPSILON);
        assertEquals(500.0, fromDistances.getY(DistanceUnit.MM), EPSILON);
        assertEquals(0.0, fromPolar.getX(DistanceUnit.MM), EPSILON);
        assertEquals(1000.0, fromPolar.getY(DistanceUnit.MM), EPSILON);
    }

    @Test
    void magnitudeAndDirectionUseTheVectorComponents() {
        Vector2D vector = new Vector2D(DistanceUnit.METER, 3.0, 4.0);

        assertEquals(5.0, vector.magnitude().toMeters(), EPSILON);
        assertEquals(53.13010235415598, vector.direction().toDegrees(), EPSILON);
    }

    @Test
    void normalizeKeepsDirectionAndUnitMagnitude() {
        Vector2D normalized = new Vector2D(DistanceUnit.METER, 3.0, 4.0).normalize();

        assertEquals(1.0, normalized.magnitude().toMeters(), EPSILON);
        assertEquals(0.6, normalized.getX(DistanceUnit.METER), EPSILON);
        assertEquals(0.8, normalized.getY(DistanceUnit.METER), EPSILON);

        Vector2D zero = new Vector2D();
        assertEquals(zero, zero.normalize());
    }

    @Test
    void normalizeMaxScalesByMaximumAbsoluteComponent() {
        Vector2D normalized = new Vector2D(DistanceUnit.METER, -6.0, 3.0).normalizeMax();

        assertEquals(-1.0, normalized.getX(DistanceUnit.METER), EPSILON);
        assertEquals(0.5, normalized.getY(DistanceUnit.METER), EPSILON);
        assertEquals(0.0, new Vector2D().normalizeMax().magnitude().toMeters(), EPSILON);
    }

    @Test
    void arithmeticAndScalingCombineComponents() {
        Vector2D first = new Vector2D(DistanceUnit.METER, 1.0, 2.0);
        Vector2D second = new Vector2D(DistanceUnit.CM, 50.0, 100.0);

        Vector2D sum = first.add(second);
        assertEquals(1.5, sum.getX(DistanceUnit.METER), EPSILON);
        assertEquals(3.0, sum.getY(DistanceUnit.METER), EPSILON);

        Vector2D difference = first.subtract(second);
        assertEquals(0.5, difference.getX(DistanceUnit.METER), EPSILON);
        assertEquals(1.0, difference.getY(DistanceUnit.METER), EPSILON);

        Vector2D scaled = first.scale(2.0);
        assertEquals(2.0, scaled.getX(DistanceUnit.METER), EPSILON);
        assertEquals(4.0, scaled.getY(DistanceUnit.METER), EPSILON);

        Vector2D distanceScaled = first.scale(Distance.fromMeters(0.5));
        assertEquals(0.5, distanceScaled.getX(DistanceUnit.METER), EPSILON);
        assertEquals(1.0, distanceScaled.getY(DistanceUnit.METER), EPSILON);
    }

    @Test
    void rotateRecomputesMagnitudeAndDirection() {
        Vector2D vector =
            new Vector2D(DistanceUnit.METER, 1.0, 0.0).rotate(Angle.fromDegrees(90.0));

        assertEquals(1.0, vector.magnitude().toMeters(), EPSILON);
        assertEquals(0.0, vector.getX(DistanceUnit.METER), EPSILON);
        assertEquals(1.0, vector.getY(DistanceUnit.METER), EPSILON);
    }
}
