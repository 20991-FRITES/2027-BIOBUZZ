package org.firstinspires.ftc.teamcode.utils.geometry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.junit.jupiter.api.Test;

class DistanceTest {
    private static final double EPSILON = 1e-9;

    @Test
    void factoriesAndDefaultConstructZero() {
        assertEquals(0.0, new Distance().toMillimeters(), EPSILON);
        assertEquals(25.4, Distance.fromInches(1.0).toMillimeters(), EPSILON);
        assertEquals(10.0, Distance.fromCentimeters(1.0).toMillimeters(), EPSILON);
        assertEquals(1000.0, Distance.fromMeters(1.0).toMillimeters(), EPSILON);
        assertEquals(1.0, Distance.fromMillimeters(1.0).toMillimeters(), EPSILON);
    }

    @Test
    void convertsToSupportedUnits() {
        Distance distance = Distance.fromInches(12.0);

        assertEquals(304.8, distance.getValue(DistanceUnit.MM), EPSILON);
        assertEquals(30.48, distance.getValue(DistanceUnit.CM), EPSILON);
        assertEquals(0.3048, distance.toMeters(), EPSILON);
        assertEquals(12.0, distance.toInches(), EPSILON);
    }

    @Test
    void arithmeticUsesMillimetersAndReturnsMillimeterDistances() {
        Distance oneMeter = Distance.fromMeters(1.0);
        Distance tenCentimeters = Distance.fromCentimeters(10.0);

        assertEquals(1100.0, oneMeter.add(tenCentimeters).toMillimeters(), EPSILON);
        assertEquals(900.0, oneMeter.subtract(tenCentimeters).toMillimeters(), EPSILON);
        assertEquals(-1000.0, oneMeter.negate().toMillimeters(), EPSILON);
        assertEquals(2000.0, oneMeter.multiply(2.0).toMillimeters(), EPSILON);
        assertEquals(500.0, oneMeter.divide(2.0).toMillimeters(), EPSILON);
    }

    @Test
    void distanceDivisionAndRatioAreHandledSeparately() {
        Distance oneMeter = Distance.fromMeters(1.0);
        Distance tenCentimeters = Distance.fromCentimeters(10.0);

        assertEquals(10.0, oneMeter.divide(tenCentimeters).toMillimeters(), EPSILON);
        assertEquals(10.0, oneMeter.ratio(tenCentimeters), EPSILON);
        assertEquals(500.0, oneMeter.halve().toMillimeters(), EPSILON);
    }

    @Test
    void isZeroComparesRawValueAndComparisonsUseConvertedValues() {
        assertTrue(new Distance().isZero());
        assertTrue(Distance.fromMeters(0.0).isZero());
        assertFalse(Distance.fromMeters(0.001).isZero());

        Distance meter = Distance.fromMeters(1.0);
        Distance inch = Distance.fromInches(40.0);
        assertTrue(meter.leq(inch));
        assertTrue(inch.geq(meter));
        assertFalse(inch.leq(meter));
        assertFalse(meter.geq(inch));
    }

    @Test
    void toStringUsesMetersAndThreeDecimalPlaces() {
        assertEquals("1.000 m", Distance.fromMeters(1.0).toString());
        assertEquals("0.305 m", Distance.fromInches(12.0).toString());
    }
}
