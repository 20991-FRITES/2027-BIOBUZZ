package utils;

import com.qualcomm.hardware.lynx.LynxController;
import com.qualcomm.hardware.lynx.LynxModule;

import java.lang.reflect.InvocationTargetException;

import config.LynxHub;

public class DeviceConfig<T> {
    public final Class<T> deviceClass;
    public final LynxHub hub;
    public final int port;

    public DeviceConfig(Class<T> deviceClass, LynxHub hub, int port) {
        this.deviceClass = deviceClass;
        this.hub = hub;
        this.port = port;
    }

    public T create(LynxModuleEx hubs) throws InvocationTargetException, IllegalAccessException, InstantiationException {
        return deviceClass.getDeclaredConstructors()[0].newInstance(
                hubs.getControllers().get(hub.getAddress()),
                port
        );
    }
}