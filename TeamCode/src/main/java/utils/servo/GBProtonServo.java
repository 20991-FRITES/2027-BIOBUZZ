package utils.servo;

import androidx.annotation.NonNull;
import com.qualcomm.robotcore.hardware.ServoControllerEx;
import com.qualcomm.robotcore.hardware.configuration.typecontainers.ServoConfigurationType;
import utils.geometry.Angle;

public class GBProtonServo extends ServoImplExEx {
    public GBProtonServo(
        ServoControllerEx controller, int portNumber, @NonNull ServoConfigurationType servoType
    ) {
        super(controller, portNumber, servoType, PwmRangeEx.defaultRange, Angle.fromDegrees(189));
    }
}
