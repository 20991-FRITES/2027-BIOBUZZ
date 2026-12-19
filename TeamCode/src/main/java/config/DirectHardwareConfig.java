package config;

import com.acmerobotics.dashboard.config.Config;
import utils.DeviceConfig;
import utils.servo.AxonMini;
import utils.servo.GBProtonServo;

@Config
public class DirectHardwareConfig {
    public static DeviceConfig<AxonMini> axon1 =
        new DeviceConfig<>(AxonMini.class, LynxHub.CONTROL_HUB, 0);
}
