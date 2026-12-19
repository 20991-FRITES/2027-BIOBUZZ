package lib.servo;

import androidx.annotation.NonNull;
import com.qualcomm.robotcore.hardware.ServoControllerEx;
import com.qualcomm.robotcore.hardware.configuration.ServoFlavor;
import com.qualcomm.robotcore.hardware.configuration.annotations.DeviceProperties;
import com.qualcomm.robotcore.hardware.configuration.annotations.ServoType;
import com.qualcomm.robotcore.hardware.configuration.typecontainers.ServoConfigurationType;
import utils.geometry.Angle;

@ServoType(
    flavor = ServoFlavor.STANDARD, xmlTag = "revSRSV2", usPulseLower = 500, usPulseUpper = 2500
)
@DeviceProperties(name = "REV Smart Robot Servo V2", xmlTag = "revSRSV2", defaultDevice = false)
public class RevSRSV2 extends ServoImplExEx {
    public RevSRSV2(
        ServoControllerEx controller, int portNumber, @NonNull ServoConfigurationType servoType
    ) {
        super(controller, portNumber, servoType, PwmRangeEx.fullRange, Angle.fromDegrees(270));
    }
}
