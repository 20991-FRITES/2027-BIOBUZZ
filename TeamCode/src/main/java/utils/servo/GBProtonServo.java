package utils.servo;

import androidx.annotation.NonNull;
import com.qualcomm.robotcore.hardware.ServoControllerEx;
import com.qualcomm.robotcore.hardware.configuration.ServoFlavor;
import com.qualcomm.robotcore.hardware.configuration.annotations.DeviceProperties;
import com.qualcomm.robotcore.hardware.configuration.annotations.ServoType;
import com.qualcomm.robotcore.hardware.configuration.typecontainers.ServoConfigurationType;
import utils.geometry.Angle;

@ServoType(flavor = ServoFlavor.STANDARD, xmlTag = "gbProton")
@DeviceProperties(name = "GB Proton Servo", xmlTag = "gbProton", defaultDevice = false)
public class GBProtonServo extends ServoImplExEx {
    public GBProtonServo(
        ServoControllerEx controller, int portNumber, @NonNull ServoConfigurationType servoType
    ) {
        super(controller, portNumber, servoType, PwmRangeEx.defaultRange, Angle.fromDegrees(189));
    }
}
