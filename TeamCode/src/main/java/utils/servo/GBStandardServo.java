package utils.servo;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.hardware.configuration.typecontainers.ServoConfigurationType;
import utils.geometry.Angle;

public class GBStandardServo extends ServoImplExEx {
    public GBStandardServo(ServoImplEx servoImplEx) {
        super(
            servoImplEx,
            ServoConfigurationType.getStandardServoType(),
            PwmRangeEx.fullRange,
            Angle.fromDegrees(300)
        );
    }

    public GBStandardServo(HardwareMap hardwareMap, String name) {
        this(hardwareMap.get(ServoImplEx.class, name));
    }
}
