package org.firstinspires.ftc.teamcode.utils.servo;

import androidx.annotation.NonNull;
import com.qualcomm.robotcore.hardware.ServoControllerEx;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.hardware.configuration.typecontainers.ServoConfigurationType;
import org.firstinspires.ftc.teamcode.utils.geometry.Angle;

public class ServoImplExEx extends ServoImplEx {
    private final Angle range;

    public ServoImplExEx(
        ServoImplEx servoImplEx,
        @NonNull ServoConfigurationType servoType,
        PwmRange pwmRange,
        Angle range
    ) {
        super(
            (ServoControllerEx) servoImplEx.getController(), servoImplEx.getPortNumber(), servoType
        );
        this.setPwmRange(pwmRange);
        this.range = range;
    }

    public void setPosition(Angle angle) {
        Angle normalized = angle.normalize(Angle.fromDegrees(0), Angle.fromDegrees(360));
        double ratio = Math.clamp(normalized.ratio(range), 0.0, 1.0);
        super.setPosition(ratio);
    }
}
