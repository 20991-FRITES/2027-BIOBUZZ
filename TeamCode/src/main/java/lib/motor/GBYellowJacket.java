package lib.motor;

import com.qualcomm.robotcore.hardware.DcMotorController;
import com.qualcomm.robotcore.hardware.configuration.typecontainers.MotorConfigurationType;

public class GBYellowJacket extends DcMotorImplExEx {
    public GBYellowJacket(DcMotorController controller, int portNumber, YellowJacketType type) {
        this(controller, portNumber, type.rpm);
    }

    public GBYellowJacket(DcMotorController controller, int portNumber, int rpm) {
        super(controller, portNumber, Direction.FORWARD, createConfig(rpm));
    }

    private static MotorConfigurationType createConfig(int rpm) {
        MotorConfigurationType config = new MotorConfigurationType();
        config.setMaxRPM(rpm);
        config.setTicksPerRev((double) (28 * 6000) / rpm);
        return config;
    }
}
