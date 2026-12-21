package org.firstinspires.ftc.teamcode.utils.servo;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.ServoControllerEx;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.hardware.configuration.ServoFlavor;
import com.qualcomm.robotcore.hardware.configuration.annotations.DeviceProperties;
import com.qualcomm.robotcore.hardware.configuration.annotations.ServoType;
import com.qualcomm.robotcore.hardware.configuration.typecontainers.ServoConfigurationType;
import org.firstinspires.ftc.teamcode.utils.geometry.Angle;

@ServoType(
    flavor = ServoFlavor.CUSTOM, xmlTag = "gbStandard", usPulseLower = 500, usPulseUpper = 2500
)
@DeviceProperties(
    name = "GB 2000 Series Dual Mode Servo", xmlTag = "gbStandard", defaultDevice = false
)
public class GBStandardServo extends ServoImplExEx {
    public GBStandardServo(ServoControllerEx servoController,
                           int portNumber) {
        super(
            servoController,
            portNumber,
            ServoConfigurationType.getStandardServoType(),
            PwmRangeEx.fullRange,
            Angle.fromDegrees(300)
        );
    }
}
