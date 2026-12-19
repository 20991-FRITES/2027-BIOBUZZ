package utils.servo;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.hardware.configuration.typecontainers.ServoConfigurationType;
import utils.geometry.Angle;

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
