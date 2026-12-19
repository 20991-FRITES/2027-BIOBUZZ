package utils;

import com.qualcomm.robotcore.hardware.HardwareDevice;

import config.LynxHub;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.List;

public class DeviceConfig<T> {
    public final Class<T> deviceClass;
    public final LynxHub hub;
    public final int port;

    public DeviceConfig(Class<T> deviceClass, LynxHub hub, int port) {
        this.deviceClass = deviceClass;
        this.hub = hub;
        this.port = port;
    }

    public T create(List<LynxModuleEx> hubs) {
        try {
            Constructor<?> constructor = Arrays.stream(
                            deviceClass.getConstructors()
                    )
                    .filter(c -> {
                        Class<?>[] params = c.getParameterTypes();
                        return params.length == 2 && params[1] == int.class;
                    })
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException(
                            "No compatible constructor found for " + deviceClass.getSimpleName()
                    ));

            Class<?> controllerType = constructor.getParameterTypes()[0];

            LynxModuleEx module = hubs.stream()
                    .filter(h -> h.getModuleAddress() == hub.getAddress())
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Hub not found"));

            HardwareDevice controller = module.getControllers().stream()
                    .filter(controllerType::isInstance)
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Controller not found"));

            return deviceClass.cast(constructor.newInstance(controller, port));

        } catch (Exception e) {
            throw new RuntimeException("Failed to create " + deviceClass.getSimpleName(), e);
        }
    }
}