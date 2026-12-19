package lib.servo;

import androidx.annotation.NonNull;
import com.qualcomm.robotcore.hardware.ServoControllerEx;
import com.qualcomm.robotcore.hardware.configuration.ServoFlavor;
import com.qualcomm.robotcore.hardware.configuration.annotations.DeviceProperties;
import com.qualcomm.robotcore.hardware.configuration.annotations.ServoType;
import com.qualcomm.robotcore.hardware.configuration.typecontainers.ServoConfigurationType;
import utils.geometry.Angle;

@ServoType(
    flavor = ServoFlavor.STANDARD, xmlTag = "gbStandard", usPulseLower = 500, usPulseUpper = 2500
)
@DeviceProperties(name = "GB Standard Servo", xmlTag = "gbStandard", defaultDevice = false)
public class GBStandardServo extends ServoImplExEx {
    public GBStandardServo(
        ServoControllerEx controller, int portNumber, @NonNull ServoConfigurationType servoType
    ) {
        super(controller, portNumber, servoType, PwmRangeEx.fullRange, Angle.fromDegrees(300));
    }
}
