package utils.servo;

import com.qualcomm.robotcore.hardware.ServoControllerEx;
import com.qualcomm.robotcore.hardware.configuration.typecontainers.ServoConfigurationType;
import utils.geometry.Angle;

public class AxonMini extends ServoImplExEx {
    public AxonMini(ServoControllerEx controller, int portNumber) {
        super(
            controller,
            portNumber,
            ServoConfigurationType.getStandardServoType(),
            PwmRangeEx.fullRange,
            Angle.fromDegrees(350)
        );
    }
}
