package org.firstinspires.ftc.teamcode.utils.mock;

import com.qualcomm.robotcore.hardware.ServoControllerEx;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.hardware.configuration.ServoFlavor;
import com.qualcomm.robotcore.hardware.configuration.annotations.DeviceProperties;
import com.qualcomm.robotcore.hardware.configuration.annotations.ServoType;

import org.firstinspires.ftc.teamcode.utils.geometry.Angle;
import org.firstinspires.ftc.teamcode.utils.servo.AxonMini;

@ServoType(
        flavor = ServoFlavor.CUSTOM, usPulseLower = 500, usPulseUpper = 2500, xmlTag = "AxonMiniMock"
)
@DeviceProperties(name = "Axon MINI Servo MK2 Mock", xmlTag = "AxonMiniMock", defaultDevice = false)
public class AxonMiniMock extends AxonMini {
    AnalogAxonInputMock encoder;

    public AxonMiniMock(ServoControllerEx controller, int portNumber) {
        super(controller, portNumber);
    }

    public void associateMockEncoder(AnalogAxonInputMock encoder) {
        this.encoder = encoder;
    }

    @Override
    public synchronized void setPosition(double position) {
        super.setPosition(position);
        encoder.setAxonPosition(position);
    }

    @Override
    public void setPosition(Angle angle) {
        super.setPosition(angle);
        encoder.setAxonPosition(angle);
    }
}
