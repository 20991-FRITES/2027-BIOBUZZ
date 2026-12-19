package config;

import com.acmerobotics.dashboard.config.Config;
import lib.DeviceConfig;
import lib.servo.AxonMini;

@Config
public class DirectHardwareConfig {
    public static DeviceConfig<AxonMini> axon1 =
        new DeviceConfig<>(AxonMini.class, LynxHub.CONTROL_HUB, 0);
}
