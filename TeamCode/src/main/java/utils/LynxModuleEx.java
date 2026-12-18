package utils;

import com.qualcomm.hardware.lynx.LynxController;
import com.qualcomm.hardware.lynx.LynxDcMotorController;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.hardware.lynx.LynxServoController;
import com.qualcomm.hardware.lynx.LynxUsbDevice;

import java.util.List;

public class LynxModuleEx extends LynxModule {
    public LynxModuleEx(LynxUsbDevice lynxUsbDevice, int moduleAddress, boolean isParent, boolean isUserModule) {
        super(lynxUsbDevice, moduleAddress, isParent, isUserModule);
    }

    public List<LynxController> getControllers() {
        return controllers;
    }

    public <T extends LynxController> T getController(Class<T> type) {
        for (LynxController controller : controllers) {
            if (type.isInstance(controller)) {
                return type.cast(controller);
            }
        }

        throw new IllegalStateException(
                "No controller of type " + type.getSimpleName() + " found!"
        );
    }
}
