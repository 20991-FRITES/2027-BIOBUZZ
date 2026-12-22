package org.firstinspires.ftc.teamcode.utils.pidfl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;

class PIDFLControllerMotorTest {
    private final double[] velocity = {0.0};

    private DcMotorEx motor(double initialVelocity) {
        velocity[0] = initialVelocity;
        return (DcMotorEx) Proxy.newProxyInstance(
            DcMotorEx.class.getClassLoader(),
            new Class<?>[] {DcMotorEx.class},
            (proxy, method, args) -> {
                if (method.getName().equals("getVelocity")) {
                    return velocity[0];
                }
                if (method.getReturnType().equals(boolean.class)) {
                    return false;
                }
                if (method.getReturnType().equals(int.class)
                    || method.getReturnType().equals(long.class)) {
                    return 0;
                }
                if (method.getReturnType().equals(double.class)) {
                    return 0.0;
                }
                return null;
            }
        );
    }

    @Test
    void nearZeroTargetAndErrorReturnsZero() {
        MotorController controller = new MotorController(
            motor(0.4),
            100.0,
            new PIDFLCoefficients(0.1, 0.0, 0.0, 0.0, 0.0)
        );

        assertEquals(0.0, controller.get(0.5), 1e-9);
        assertEquals(0.1, controller.savedError(), 1e-9);
    }

    @Test
    void normalTargetUsesVelocityErrorWithProportionalControl() {
        MotorController controller = new MotorController(
            motor(40.0),
            100.0,
            new PIDFLCoefficients(0.1, 0.0, 0.0, 0.0, 0.0)
        );

        assertEquals(1.0, controller.get(50.0), 1e-6);
        assertEquals(10.0, controller.savedError(), 1e-9);
    }

    @Test
    void constructorWithoutCoefficientsAllowsCoefficientsToBeSetLater() {
        PIDFLControllerMotor controller = new PIDFLControllerMotor(motor(0.0), 100.0);
        PIDFLCoefficients coefficients =
            new PIDFLCoefficients(0.2, 0.1, 0.05, 0.02, 0.01);

        controller.setCoefficients(coefficients);

        assertEquals(coefficients, controller.getCoefficients());
        assertFalse(controller.isAtTarget(0.0));
    }

    private static class MotorController extends PIDFLControllerMotor {
        MotorController(DcMotorEx motor, double maxVelocity, PIDFLCoefficients coefficients) {
            super(motor, maxVelocity, coefficients);
        }

        double savedError() {
            return error;
        }
    }
}
