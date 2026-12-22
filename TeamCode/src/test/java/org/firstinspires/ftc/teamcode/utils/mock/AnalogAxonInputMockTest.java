package org.firstinspires.ftc.teamcode.utils.mock;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.qualcomm.robotcore.hardware.AnalogInputController;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import org.firstinspires.ftc.teamcode.utils.geometry.Angle;
import org.junit.jupiter.api.Test;

class AnalogAxonInputMockTest {
    private AnalogAxonInputMock createMock() {
        AnalogInputController controller = (AnalogInputController) Proxy.newProxyInstance(
            AnalogInputController.class.getClassLoader(),
            new Class<?>[] {AnalogInputController.class},
            (proxy, method, args) -> {
                if (method.getReturnType().equals(double.class)) {
                    return 0.0;
                }
                if (method.getReturnType().equals(int.class)
                    || method.getReturnType().equals(long.class)) {
                    return 0;
                }
                if (method.getReturnType().equals(boolean.class)) {
                    return false;
                }
                return null;
            }
        );
        return new AnalogAxonInputMock(controller, 0);
    }

    private double getDoubleField(AnalogAxonInputMock mock, String name) throws Exception {
        Field field = AnalogAxonInputMock.class.getDeclaredField(name);
        field.setAccessible(true);
        return field.getDouble(mock);
    }

    private static double invokeClamp(double value, double min, double max) throws Exception {
        Method method =
            AnalogAxonInputMock.class.getDeclaredMethod("clamp", double.class, double.class,
                double.class);
        method.setAccessible(true);
        return (double) method.invoke(null, value, min, max);
    }

    private static double invokeInterpolate(
        double[] x,
        double[] y,
        double value
    ) throws Exception {
        Method method = AnalogAxonInputMock.class.getDeclaredMethod(
            "interpolate", double[].class, double[].class, double.class
        );
        method.setAccessible(true);
        return (double) method.invoke(null, x, y, value);
    }

    @Test
    void reportsMaximumEncoderVoltage() {
        assertEquals(3.3, createMock().getMaxVoltage(), 1e-9);
    }

    @Test
    void supplyVoltageAndLoadTorqueAreClamped() throws Exception {
        AnalogAxonInputMock mock = createMock();

        mock.setSupplyVoltage(0.0);
        assertEquals(4.8, getDoubleField(mock, "supplyVoltage"), 1e-9);

        mock.setSupplyVoltage(10.0);
        assertEquals(8.4, getDoubleField(mock, "supplyVoltage"), 1e-9);

        mock.setLoadTorque(-5.0);
        assertEquals(0.0, getDoubleField(mock, "loadTorque"), 1e-9);

        mock.setLoadTorque(12.0);
        assertEquals(12.0, getDoubleField(mock, "loadTorque"), 1e-9);
    }

    @Test
    void normalizedPositionIsClampedAndAppliedToTheTarget() throws Exception {
        AnalogAxonInputMock mock = createMock();

        mock.setAxonPosition(-1.0);
        assertEquals(0.0, getDoubleField(mock, "targetPosition"), 1e-9);

        mock.setAxonPosition(2.0);
        assertEquals(1.0, getDoubleField(mock, "targetPosition"), 1e-9);
    }

    @Test
    void anglePositionMapsTheMechanicalRangeAroundCenter() throws Exception {
        AnalogAxonInputMock minimum = createMock();
        minimum.setAxonPosition(Angle.fromDegrees(-175.0));
        assertEquals(0.0, getDoubleField(minimum, "targetPosition"), 1e-9);

        AnalogAxonInputMock center = createMock();
        center.setAxonPosition(Angle.fromDegrees(0.0));
        assertEquals(0.5, getDoubleField(center, "targetPosition"), 1e-9);

        AnalogAxonInputMock maximum = createMock();
        maximum.setAxonPosition(Angle.fromDegrees(175.0));
        assertEquals(1.0, getDoubleField(maximum, "targetPosition"), 1e-9);
    }

    @Test
    void clampAndInterpolationHandleBounds() throws Exception {
        assertEquals(-2.0, invokeClamp(-5.0, -2.0, 2.0), 1e-9);
        assertEquals(2.0, invokeClamp(5.0, -2.0, 2.0), 1e-9);
        assertEquals(1.0, invokeClamp(1.0, -2.0, 2.0), 1e-9);

        double[] values = {4.8, 6.0, 7.4, 8.4};
        double[] output = {20.0, 25.0, 30.0, 33.0};

        assertEquals(20.0, invokeInterpolate(values, output, 4.0), 1e-9);
        assertEquals(33.0, invokeInterpolate(values, output, 9.0), 1e-9);
        assertEquals(27.5, invokeInterpolate(values, output, 6.7), 1e-9);
    }
}
