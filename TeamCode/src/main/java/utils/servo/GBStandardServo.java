package utils.servo;

import androidx.annotation.NonNull;
import com.qualcomm.robotcore.hardware.ServoControllerEx;
import com.qualcomm.robotcore.hardware.configuration.typecontainers.ServoConfigurationType;
import utils.geometry.Angle;

public class GBStandardServo extends ServoImplExEx {
    public GBStandardServo(
        ServoControllerEx controller, int portNumber, @NonNull ServoConfigurationType servoType
    ) {
        super(controller, portNumber, servoType, PwmRangeEx.fullRange, Angle.fromDegrees(300));
    }
}
