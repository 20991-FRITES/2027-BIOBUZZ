package org.firstinspires.ftc.teamcode.utils.geometry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.UnnormalizedAngleUnit;
import org.junit.jupiter.api.Test;

class AngleTest {
    private static final double EPSILON = 1e-9;

    @Test
    void defaultAndFactoryConstructorsSetZero() {
        assertEquals(0.0, new Angle().toUnnormalizedRadians(), EPSILON);
        assertEquals(0.0, Angle.fromDegrees(0.0).toUnnormalizedDegrees(), EPSILON);
        assertEquals(0.0, Angle.fromRadians(0.0).toUnnormalizedRadians(), EPSILON);
    }

    @Test
    void convertsBetweenUnnormalizedUnits() {
        Angle angle = Angle.fromDegrees(90.0);

        assertEquals(Math.PI / 2.0, angle.get(UnnormalizedAngleUnit.RADIANS), EPSILON);
        assertEquals(90.0, angle.get(UnnormalizedAngleUnit.DEGREES), EPSILON);
        assertEquals(Math.PI / 2.0, angle.toUnnormalizedRadians(), EPSILON);
        assertEquals(90.0, angle.toUnnormalizedDegrees(), EPSILON);
    }

    @Test
    void convertsToNormalizedUnits() {
        Angle angle = Angle.fromDegrees(450.0);

        assertEquals(90.0, angle.get(AngleUnit.DEGREES), EPSILON);
        assertEquals(Math.PI / 2.0, angle.get(AngleUnit.RADIANS), EPSILON);
        assertEquals(90.0, angle.toDegrees(), EPSILON);
        assertEquals(Math.PI / 2.0, angle.toRadians(), EPSILON);
        assertEquals(450.0, angle.toUnnormalizedDegrees(), EPSILON);
    }

    @Test
    void acceptsNormalizedAndUnnormalizedUnitsInConstructors() {
        Angle normalized = new Angle(AngleUnit.DEGREES, 450.0);
        Angle unnormalized = new Angle(UnnormalizedAngleUnit.DEGREES, 450.0);

        assertEquals(450.0, normalized.toUnnormalizedDegrees(), EPSILON);
        assertEquals(450.0, unnormalized.toUnnormalizedDegrees(), EPSILON);
    }

    @Test
    void arithmeticOperationsPreserveUnnormalizedValues() {
        Angle first = Angle.fromDegrees(90.0);
        Angle second = Angle.fromDegrees(30.0);

        assertEquals(120.0, first.add(second).toUnnormalizedDegrees(), EPSILON);
        assertEquals(60.0, first.subtract(second).toUnnormalizedDegrees(), EPSILON);
        assertEquals(-90.0, first.negate().toUnnormalizedDegrees(), EPSILON);
        assertEquals(180.0, first.multiply(2.0).toUnnormalizedDegrees(), EPSILON);
        assertEquals(45.0, first.divide(2.0).toUnnormalizedDegrees(), EPSILON);
        assertEquals(3.0, first.ratio(second), EPSILON);
    }

    @Test
    void absReturnsAPositiveAngle() {
        assertEquals(45.0, Angle.fromDegrees(-45.0).abs().toUnnormalizedDegrees(), EPSILON);
        assertEquals(45.0, Angle.fromDegrees(45.0).abs().toUnnormalizedDegrees(), EPSILON);
    }

    @Test
    void trigFunctionsUseUnnormalizedRadians() {
        Angle angle = Angle.fromDegrees(90.0);

        assertEquals(1.0, angle.sin(), EPSILON);
        assertEquals(0.0, angle.cos(), EPSILON);
        assertEquals(1.633123935319537e16, angle.tan(), 1e5);
    }

    @Test
    void tanMatchesJavaMathForArbitraryAngle() {
        Angle angle = Angle.fromDegrees(45.0);

        assertEquals(Math.tan(Math.toRadians(45.0)), angle.tan(), EPSILON);
    }

    @Test
    void isNaNDetectsNaNValues() {
        assertFalse(Angle.fromRadians(1.0).isNaN());
        assertTrue(Angle.fromRadians(Double.NaN).isNaN());
    }

    @Test
    void defaultNormalizeUsesHalfOpenMinus180To180Range() {
        assertEquals(-179.0,
            Angle.fromDegrees(181.0).normalize().toUnnormalizedDegrees(),
            EPSILON);
        assertEquals(179.0,
            Angle.fromDegrees(-181.0).normalize().toUnnormalizedDegrees(),
            EPSILON);
        assertEquals(-180.0,
            Angle.fromDegrees(-180.0).normalize().toUnnormalizedDegrees(),
            EPSILON);
        assertEquals(-180.0,
            Angle.fromDegrees(540.0).normalize().toUnnormalizedDegrees(),
            EPSILON);
    }

    @Test
    void normalizeSupportsCustomRanges() {
        Angle min = Angle.fromDegrees(0.0);
        Angle max = Angle.fromDegrees(360.0);

        assertEquals(0.0, Angle.fromDegrees(360.0).normalize(min, max).toUnnormalizedDegrees(), EPSILON);
        assertEquals(270.0, Angle.fromDegrees(-90.0).normalize(min, max).toUnnormalizedDegrees(), EPSILON);
        assertEquals(359.0, Angle.fromDegrees(719.0).normalize(min, max).toUnnormalizedDegrees(), EPSILON);
    }

    @Test
    void normalizeRejectsRangesThatAreNotPositive() {
        Angle zero = Angle.fromDegrees(0.0);
        Angle one = Angle.fromDegrees(1.0);

        assertThrows(IllegalArgumentException.class, () ->
            zero.normalize(zero, zero));
        assertThrows(IllegalArgumentException.class, () ->
            one.normalize(one, zero));
    }

    @Test
    void comparisonMethodsUseUnnormalizedValues() {
        Angle minusOne = Angle.fromDegrees(-1.0);
        Angle plusOne = Angle.fromDegrees(1.0);

        assertTrue(minusOne.leq(plusOne));
        assertTrue(minusOne.leq(minusOne));
        assertFalse(plusOne.leq(minusOne));
        assertTrue(plusOne.geq(minusOne));
        assertTrue(plusOne.geq(plusOne));
        assertFalse(minusOne.geq(plusOne));
    }

    @Test
    void toStringUsesTwoDecimalPlacesAndEnglishLocale() {
        Angle angle = Angle.fromDegrees(12.345);

        assertEquals("12.35 DEGREES", angle.toString());
        assertEquals("12.35 DEGREES", angle.toString(true));
        assertEquals("12.35 DEGREES", angle.toString(false));
    }

    @Test
    void toStringShowsUnnormalizedValueWhenRequested() {
        Angle angle = Angle.fromDegrees(450.0);

        assertEquals("90.00 DEGREES", angle.toString(true));
        assertEquals("450.00 DEGREES", angle.toString(false));
    }
}
