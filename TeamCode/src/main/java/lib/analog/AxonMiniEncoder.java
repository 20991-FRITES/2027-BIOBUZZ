package lib.analog;

import com.qualcomm.robotcore.hardware.AnalogInputController;
import com.qualcomm.robotcore.hardware.configuration.annotations.AnalogSensorType;
import com.qualcomm.robotcore.hardware.configuration.annotations.DeviceProperties;

import config.TurretConfig;
import utils.geometry.Angle;

@AnalogSensorType
@DeviceProperties(name = "Axon Mini Encoder", xmlTag = "axonMiniEncoder")
public class AxonMiniEncoder extends AnalogInputEx{
    /**
     * Constructor
     *
     * @param controller AnalogInput controller this channel is attached to
     * @param channel    channel on the analog input controller
     */
    public AxonMiniEncoder(AnalogInputController controller, int channel) {
        super(controller, channel);
    }

    public Angle getAngle() {
        double pos = this.getVoltage() / this.getMaxVoltage();
        return Angle.fromDegrees(360)
                .multiply(pos);
    }
}
