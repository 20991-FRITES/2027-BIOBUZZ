package org.firstinspires.ftc.teamcode.utils.pidfl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.firstinspires.ftc.teamcode.utils.TimeHelpers;
import org.junit.jupiter.api.Test;

class PIDFLControllerTest {
    private static final double EPSILON = 1e-6;

    private static class TestController extends PIDFLController {
        TestController(PIDFLCoefficients coefficients) {
            super(coefficients);
        }

        void setLastTime(double lastTime) {
            this.lastTime = lastTime;
        }

        void setIntegral(double integral) {
            this.integral = integral;
        }

        void setPreviousError(double previousError) {
            this.previousError = previousError;
        }

        double clampForTest(double value) {
            return clamp(value);
        }
    }

    @Test
    void storesAndReplacesCoefficients() {
        PIDFLController controller = new PIDFLController();
        PIDFLCoefficients first = new PIDFLCoefficients(1.0, 2.0, 3.0, 4.0, 5.0);
        PIDFLCoefficients second = new PIDFLCoefficients(5.0, 4.0, 3.0, 2.0, 1.0);

        controller.setCoefficients(first);
        assertEquals(first, controller.getCoefficients());

        controller.setCoefficients(second);
        assertEquals(second, controller.getCoefficients());
    }

    @Test
    void targetChecksUseAbsoluteError() {
        PIDFLController controller = new PIDFLController();

        controller.setError(0.9);
        assertTrue(controller.isAtTarget(1.0));
        assertFalse(controller.isAtTarget(0.5));

        controller.setError(0.25);
        assertTrue(controller.isStableAtTarget(0.5, 0.3));
    }

    @Test
    void getErrorChangeComparesTheLatestAndPreviousError() {
        PIDFLController controller = new PIDFLController(
            new PIDFLCoefficients(0.0, 0.0, 0.0, 0.0, 0.0)
        );

        controller.setError(2.0);
        assertEquals(2.0, controller.getErrorChange(), EPSILON);
        controller.get();

        controller.setError(5.0);
        assertEquals(3.0, controller.getErrorChange(), EPSILON);
    }

    @Test
    void proportionalTermContributesToOutput() {
        TestController controller = new TestController(
            new PIDFLCoefficients(0.5, 0.0, 0.0, 0.0, 0.0)
        );
        controller.setLastTime(TimeHelpers.getRuntime() - 1.0);
        controller.setError(2.0);

        assertEquals(1.0, controller.get(), 0.01);
    }

    @Test
    void integralTermAccumulatesErrorOverTime() {
        TestController controller = new TestController(
            new PIDFLCoefficients(0.0, 0.5, 0.0, 0.0, 0.0)
        );
        controller.setLastTime(TimeHelpers.getRuntime() - 1.0);
        controller.setError(2.0);

        assertEquals(1.0, controller.get(), 1e-5);
    }

    @Test
    void derivativeTermUsesChangeFromPreviousError() {
        TestController controller = new TestController(
            new PIDFLCoefficients(0.0, 0.0, 0.5, 0.0, 0.0)
        );
        controller.setLastTime(TimeHelpers.getRuntime() - 1.0);
        controller.setPreviousError(1.0);
        controller.setError(3.0);

        assertEquals(1.0, controller.get(), 1e-5);
    }

    @Test
    void feedforwardAndLTermsRemainUnclampedUntilFinalClamp() {
        TestController controller = new TestController(
            new PIDFLCoefficients(0.0, 0.0, 0.0, 0.25, 0.5)
        );
        controller.setLastTime(TimeHelpers.getRuntime() - 1.0);
        controller.setError(-2.0);

        assertEquals(-0.25, controller.get(), EPSILON);
    }

    @Test
    void outputIsClampedBetweenMinusOneAndOne() {
        TestController controller = new TestController(
            new PIDFLCoefficients(10.0, 0.0, 0.0, 0.0, 0.0)
        );

        assertEquals(1.0, controller.clampForTest(10.0), EPSILON);
        assertEquals(-1.0, controller.clampForTest(-10.0), EPSILON);
        assertEquals(0.25, controller.clampForTest(0.25), EPSILON);

        controller.setLastTime(TimeHelpers.getRuntime() - 1.0);
        controller.setError(2.0);
        assertEquals(1.0, controller.get(), EPSILON);
    }
}
