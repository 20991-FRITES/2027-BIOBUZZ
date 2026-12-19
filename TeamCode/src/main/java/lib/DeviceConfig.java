
package lib;

import com.qualcomm.robotcore.hardware.HardwareDevice;
import config.LynxHub;
import java.util.Arrays;
import java.util.List;

public class DeviceConfig<T> {
    public final Class<T> deviceClass;
    public final LynxHub hub;
    public final int port;

    private final Class<? extends HardwareDevice> controllerType;
    private final DeviceFactory<T, ? extends HardwareDevice> factory;

    private DeviceConfig(
        Class<T> deviceClass,
        LynxHub hub,
        int port,
        Class<? extends HardwareDevice> controllerType,
        DeviceFactory<T, ? extends HardwareDevice> factory
    ) {
        this.deviceClass = deviceClass;
        this.hub = hub;
        this.port = port;
        this.controllerType = controllerType;
        this.factory = factory;
    }

    public static <T, C extends HardwareDevice> DeviceConfig<T> of(
        Class<T> deviceClass, LynxHub hub, int port, DeviceFactory<T, C> factory
    ) {
        Class<?> controllerType = Arrays.stream(deviceClass.getConstructors())
                                      .filter(c -> c.getParameterCount() >= 2)
                                      .filter(c -> c.getParameterTypes()[1] == int.class)
                                      .map(c -> c.getParameterTypes()[0])
                                      .filter(HardwareDevice.class ::isAssignableFrom)
                                      .findFirst()
                                      .orElseThrow(
                                          ()
                                              -> new IllegalStateException(
                                                  "No compatible controller constructor found for "
                                                  + deviceClass.getSimpleName()
                                              )
                                      );

        return new DeviceConfig<>(
            deviceClass, hub, port, controllerType.asSubclass(HardwareDevice.class), factory
        );
    }

    public T create(List<LynxModuleEx> hubs) {
        try {
            LynxModuleEx module =
                hubs.stream()
                    .filter(h -> h.getModuleAddress() == hub.getAddress())
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Hub not found"));

            HardwareDevice controller =
                module.getControllers()
                    .stream()
                    .filter(controllerType::isInstance)
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Controller not found"));

            return createDevice(controller);

        } catch (Exception e) {
            throw new RuntimeException("Failed to create " + deviceClass.getSimpleName(), e);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private T createDevice(HardwareDevice controller) {
        return (T) ((DeviceFactory) factory).create(controller, port);
    }
}
