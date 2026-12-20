package org.firstinspires.ftc.teamcode.utils.servo;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.hardware.configuration.ServoFlavor;
import com.qualcomm.robotcore.hardware.configuration.annotations.DeviceProperties;
import com.qualcomm.robotcore.hardware.configuration.annotations.ServoType;
import com.qualcomm.robotcore.hardware.configuration.typecontainers.ServoConfigurationType;
import org.firstinspires.ftc.teamcode.utils.geometry.Angle;

@ServoType(flavor = ServoFlavor.STANDARD, xmlTag = "gbProton")
@DeviceProperties(name = "GB Proton Servo", xmlTag = "gbProton", defaultDevice = false)
public class GBProtonServo extends ServoImplExEx {
    public GBProtonServo(ServoImplEx servoImplEx) {
        super(
            servoImplEx,
            ServoConfigurationType.getStandardServoType(),
            PwmRangeEx.defaultRange,
            Angle.fromDegrees(189)
        );
    }

    public GBProtonServo(HardwareMap hardwareMap, String name) {
        this(hardwareMap.get(ServoImplEx.class, name));
    }
}
