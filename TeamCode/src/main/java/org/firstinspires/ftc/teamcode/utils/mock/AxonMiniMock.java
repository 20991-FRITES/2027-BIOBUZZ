package org.firstinspires.ftc.teamcode.utils.mock;

import com.qualcomm.robotcore.hardware.ServoControllerEx;
import com.qualcomm.robotcore.hardware.configuration.ServoFlavor;
import com.qualcomm.robotcore.hardware.configuration.annotations.DeviceProperties;
import com.qualcomm.robotcore.hardware.configuration.annotations.ServoType;
import org.firstinspires.ftc.teamcode.hardware.servo.AxonMini;
import org.firstinspires.ftc.teamcode.utils.geometry.Angle;

@ServoType(
    flavor = ServoFlavor.CUSTOM, usPulseLower = 500, usPulseUpper = 2500, xmlTag = "AxonMiniMock"
)
@DeviceProperties(name = "Axon MINI Servo MK2 Mock", xmlTag = "AxonMiniMock", defaultDevice = false)
public class AxonMiniMock extends AxonMini {
    AnalogAxonInputMock encoder;

    public AxonMiniMock(ServoControllerEx controller, int portNumber) {
        super(controller, portNumber);
    }

    public void associateMockEncoder(AnalogAxonInputMock encoder) { this.encoder = encoder; }

    void forwardEncoderPosition(double position) { forwardEncoderPosition(encoder, position); }

    void forwardEncoderPosition(Angle angle) { forwardEncoderPosition(encoder, angle); }

    static void forwardEncoderPosition(AnalogAxonInputMock encoder, double position) {
        if (encoder != null)
            encoder.setAxonPosition(position);
    }

    static void forwardEncoderPosition(AnalogAxonInputMock encoder, Angle angle) {
        if (encoder != null)
            encoder.setAxonPosition(angle);
    }

    @Override
    public synchronized void setPosition(double position) {
        super.setPosition(position);
        forwardEncoderPosition(position);
    }

    @Override
    public void setPosition(Angle angle) {
        super.setPosition(angle);
        forwardEncoderPosition(angle);
    }
}
