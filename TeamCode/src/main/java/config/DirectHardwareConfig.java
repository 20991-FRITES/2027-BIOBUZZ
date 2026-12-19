package config;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.DcMotorController;
import lib.DeviceConfig;
import lib.analog.AxonMiniEncoder;
import lib.motor.GBYellowJacket;
import lib.motor.YellowJacketType;
import lib.servo.AxonMini;

@Config
public class DirectHardwareConfig {
    public static DeviceConfig<AxonMini> axon1 =
        DeviceConfig.of(AxonMini.class, LynxHub.CONTROL_HUB, 1, AxonMini::new);
    public static DeviceConfig<GBYellowJacket> motor1 = DeviceConfig.of(
        GBYellowJacket.class,
        LynxHub.CONTROL_HUB,
        2,
        (controller,
         port) -> new GBYellowJacket((DcMotorController) controller, port, YellowJacketType.RPM_312)
    );

    public static DeviceConfig<AxonMiniEncoder> axon1encoder = DeviceConfig.of(
        AxonMiniEncoder.class,
        LynxHub.CONTROL_HUB,
        1,
        AxonMiniEncoder::new
    );


}
