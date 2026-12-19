package utils.servo;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.hardware.configuration.typecontainers.ServoConfigurationType;
import utils.geometry.Angle;

public class GBProtonServo extends ServoImplExEx {
    public GBProtonServo(ServoImplEx servoImplEx) {
        super(
            servoImplEx,
            ServoConfigurationType.getStandardServoType(),
            PwmRangeEx.defaultRange,
            Angle.fromDegrees(189)
        );
    }

    public GBProtonServo(HardwareMap hardwareMap, String name) {
        this(hardwareMap.get(ServoImplEx.class, name));
    }
}
