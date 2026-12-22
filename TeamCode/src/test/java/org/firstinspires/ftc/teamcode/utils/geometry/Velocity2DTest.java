package org.firstinspires.ftc.teamcode.utils.geometry;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.junit.jupiter.api.Test;

class Velocity2DTest {
    private static final double EPSILON = 1e-9;

    @Test
    void toStringIncludesRawVelocityAndPerSecondSuffix() {
        Velocity2D velocity = new Velocity2D(
            new Vector2D(DistanceUnit.METER, 2.0, 4.0), Angle.fromDegrees(450.0), 2.0
        );

        assertEquals(
            "(Transform2D) translation=(Vector2D) x=1.000 m, y=2.000 m, rotation=225.00 DEGREES / "
                + "sec",
            velocity.toString()
        );
    }

    @Test
    void computesLinearAndAngularVelocityPerSecond() {
        Vector2D displacement = new Vector2D(DistanceUnit.METER, 2.0, 4.0);
        Velocity2D velocity = new Velocity2D(displacement, Angle.fromDegrees(180.0), 2.0);

        assertEquals(1.0, velocity.getLinearVelocity().getX(DistanceUnit.METER), EPSILON);
        assertEquals(2.0, velocity.getLinearVelocity().getY(DistanceUnit.METER), EPSILON);
        assertEquals(90.0, velocity.getAngularVelocity().toUnnormalizedDegrees(), EPSILON);
    }

    @Test
    void zeroOrNegativeIntervalUsesZeroVelocities() {
        Vector2D displacement = new Vector2D(DistanceUnit.METER, 2.0, 4.0);

        Velocity2D zero = new Velocity2D(displacement, Angle.fromDegrees(90.0), 0.0);
        Velocity2D negative = new Velocity2D(displacement, Angle.fromDegrees(90.0), -1.0);

        assertEquals(0.0, zero.getLinearVelocity().magnitude().toMeters(), EPSILON);
        assertEquals(0.0, zero.getAngularVelocity().toUnnormalizedRadians(), EPSILON);
        assertEquals(0.0, negative.getLinearVelocity().magnitude().toMeters(), EPSILON);
    }

    @Test
    void nullAngularDisplacementCreatesZeroAngularVelocity() {
        Velocity2D velocity = new Velocity2D(new Vector2D(DistanceUnit.METER, 1.0, 0.0), null, 1.0);

        assertEquals(0.0, velocity.getAngularVelocity().toUnnormalizedRadians(), EPSILON);
    }

    @Test
    void poseAndPositionConstructorsComputeVelocity() {
        Pose2D first = new Pose2D(
            DistanceUnit.METER,
            1.0,
            2.0,
            org.firstinspires.ftc.robotcore.external.navigation.AngleUnit.DEGREES,
            0.0
        );
        Pose2D second = new Pose2D(
            DistanceUnit.METER,
            3.0,
            6.0,
            org.firstinspires.ftc.robotcore.external.navigation.AngleUnit.DEGREES,
            90.0
        );

        Velocity2D fromPoses = new Velocity2D(first, second, 2.0);
        assertEquals(1.0, fromPoses.getLinearVelocity().getX(DistanceUnit.METER), EPSILON);
        assertEquals(2.0, fromPoses.getLinearVelocity().getY(DistanceUnit.METER), EPSILON);
        assertEquals(45.0, fromPoses.getAngularVelocity().toUnnormalizedDegrees(), EPSILON);

        Velocity2D fromPositions = new Velocity2D(first.getPosition(), second.getPosition(), 2.0);
        assertEquals(1.0, fromPositions.getLinearVelocity().getX(DistanceUnit.METER), EPSILON);
        assertEquals(2.0, fromPositions.getLinearVelocity().getY(DistanceUnit.METER), EPSILON);
        assertEquals(0.0, fromPositions.getAngularVelocity().toUnnormalizedRadians(), EPSILON);
    }

    @Test
    void subtractAndRawVelocityWorkPerSecond() {
        Velocity2D first = new Velocity2D(
            new Vector2D(DistanceUnit.METER, 4.0, 6.0), Angle.fromDegrees(90.0), 2.0
        );
        Velocity2D second = new Velocity2D(
            new Vector2D(DistanceUnit.METER, 1.0, 2.0), Angle.fromDegrees(10.0), 1.0
        );

        Velocity2D difference = first.subtract(second);
        assertEquals(1.0, difference.getLinearVelocity().getX(DistanceUnit.METER), EPSILON);
        assertEquals(1.0, difference.getLinearVelocity().getY(DistanceUnit.METER), EPSILON);
        assertEquals(35.0, difference.getAngularVelocity().toUnnormalizedDegrees(), EPSILON);

        assertEquals(
            1.0, difference.getRawVelocity().getTranslation().getX(DistanceUnit.METER), EPSILON
        );
        assertEquals(
            35.0, difference.getRawVelocity().getRotation().toUnnormalizedDegrees(), EPSILON
        );
    }
}
