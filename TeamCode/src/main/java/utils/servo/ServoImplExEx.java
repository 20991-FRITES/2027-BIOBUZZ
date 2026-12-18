package utils.servo;

import androidx.annotation.NonNull;
import com.qualcomm.robotcore.hardware.ServoControllerEx;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.hardware.configuration.typecontainers.ServoConfigurationType;
import utils.geometry.Angle;

public class ServoImplExEx extends ServoImplEx {
    Angle range;
    public ServoImplExEx(
        ServoControllerEx controller,
        int portNumber,
        @NonNull ServoConfigurationType servoType,
        PwmRange pwmRange,
        Angle range
    ) {
        super(controller, portNumber, servoType);
        this.setPwmRange(pwmRange);
        this.range = range;
    }

    /// Goto angle (wraps around)
    public void setPosition(Angle angle) {
        Angle normalized = angle.normalize(Angle.fromDegrees(0), Angle.fromDegrees(360));
        double ratio = Math.clamp(normalized.ratio(range), 0.0, 1.0);
        super.setPosition(ratio);
    }
}
