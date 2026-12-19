package lib;

import com.qualcomm.robotcore.hardware.HardwareDevice;

@FunctionalInterface
public interface DeviceFactory<T, C extends HardwareDevice> {
    T create(C controller, int port);
}