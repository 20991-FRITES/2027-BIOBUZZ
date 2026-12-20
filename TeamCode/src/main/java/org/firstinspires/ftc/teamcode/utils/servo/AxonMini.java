package org.firstinspires.ftc.teamcode.utils.servo;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.hardware.configuration.ServoFlavor;
import com.qualcomm.robotcore.hardware.configuration.annotations.DeviceProperties;
import com.qualcomm.robotcore.hardware.configuration.annotations.ServoType;
import com.qualcomm.robotcore.hardware.configuration.typecontainers.ServoConfigurationType;
import org.firstinspires.ftc.teamcode.utils.geometry.Angle;

@ServoType(
    flavor = ServoFlavor.STANDARD, usPulseLower = 500, usPulseUpper = 2500, xmlTag = "AxonMini"
)
@DeviceProperties(name = "Axon MINI Servo MK2", xmlTag = "AxonMini", defaultDevice = false)
public class AxonMini extends ServoImplExEx {
    public AxonMini(ServoImplEx servoImplEx) {
        super(
            servoImplEx,
            ServoConfigurationType.getStandardServoType(),
            PwmRangeEx.fullRange,
            Angle.fromDegrees(350)
        );
    }

    public AxonMini(HardwareMap hardwareMap, String name) {
        this(hardwareMap.get(ServoImplEx.class, name));
    }
}
