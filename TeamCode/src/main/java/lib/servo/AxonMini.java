package lib.servo;

import com.qualcomm.robotcore.hardware.ServoControllerEx;
import com.qualcomm.robotcore.hardware.configuration.ServoFlavor;
import com.qualcomm.robotcore.hardware.configuration.annotations.DeviceProperties;
import com.qualcomm.robotcore.hardware.configuration.annotations.ServoType;
import com.qualcomm.robotcore.hardware.configuration.typecontainers.ServoConfigurationType;
import utils.geometry.Angle;

@ServoType(
    flavor = ServoFlavor.STANDARD, usPulseLower = 500, usPulseUpper = 2500, xmlTag = "AxonMini"
)
@DeviceProperties(name = "Axon Mini", xmlTag = "AxonMini", defaultDevice = false)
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
