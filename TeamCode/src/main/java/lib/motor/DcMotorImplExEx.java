package lib.motor;

import androidx.annotation.NonNull;
import com.qualcomm.robotcore.hardware.DcMotorController;
import com.qualcomm.robotcore.hardware.DcMotorImplEx;
import com.qualcomm.robotcore.hardware.configuration.typecontainers.MotorConfigurationType;

public class DcMotorImplExEx extends DcMotorImplEx {
    public DcMotorImplExEx(
        DcMotorController controller,
        int portNumber,
        Direction direction,
        @NonNull MotorConfigurationType motorType
    ) {
        super(controller, portNumber, direction, motorType);
    }
}
