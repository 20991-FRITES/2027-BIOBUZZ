package org.firstinspires.ftc.teamcode.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TimeHelpersTest {
    @Test
    void runtimeIsReturnedInSecondsAndIsMonotonic() {
        double first = TimeHelpers.getRuntime();
        double second = TimeHelpers.getRuntime();

        assertTrue(first >= 0.0);
        assertTrue(second >= first);
    }

    @Test
    void repeatedCallsReturnFiniteValues() {
        for (int i = 0; i < 100; i++) {
            assertTrue(Double.isFinite(TimeHelpers.getRuntime()));
        }
    }
}
