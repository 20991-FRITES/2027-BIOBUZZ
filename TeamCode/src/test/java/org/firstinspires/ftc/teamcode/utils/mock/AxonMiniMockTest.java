package org.firstinspires.ftc.teamcode.utils.mock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.qualcomm.robotcore.hardware.AnalogInputController;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import org.firstinspires.ftc.teamcode.hardware.servo.AxonMini;
import org.firstinspires.ftc.teamcode.utils.geometry.Angle;
import org.junit.jupiter.api.Test;

class AxonMiniMockTest {
    private AnalogAxonInputMock createEncoder() {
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

    private double getTarget(AnalogAxonInputMock encoder) throws Exception {
        Field field = AnalogAxonInputMock.class.getDeclaredField("targetPosition");
        field.setAccessible(true);
        return field.getDouble(encoder);
    }

    @Test
    void mockIsARegisteredAxonMiniSubclass() {
        assertTrue(AxonMini.class.isAssignableFrom(AxonMiniMock.class));
    }

    @Test
    void noEncoderIsSafeDuringForwarding() {
        AxonMiniMock.forwardEncoderPosition((AnalogAxonInputMock) null, 0.5);
        AxonMiniMock.forwardEncoderPosition((AnalogAxonInputMock) null, Angle.fromDegrees(0.0));
    }

    @Test
    void associatesEncoderAndForwardsNormalizedPosition() throws Exception {
        AnalogAxonInputMock encoder = createEncoder();

        AxonMiniMock.forwardEncoderPosition(encoder, 0.25);

        assertEquals(0.25, getTarget(encoder), 1e-9);
    }

    @Test
    void associatesEncoderAndForwardsAnglePosition() throws Exception {
        AnalogAxonInputMock encoder = createEncoder();

        AxonMiniMock.forwardEncoderPosition(encoder, Angle.fromDegrees(175.0));

        assertEquals(1.0, getTarget(encoder), 1e-9);
    }
}
