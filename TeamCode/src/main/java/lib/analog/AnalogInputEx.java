package lib.analog;

import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.AnalogInputController;

public class AnalogInputEx extends AnalogInput {
    /**
     * Constructor
     *
     * @param controller AnalogInput controller this channel is attached to
     * @param channel    channel on the analog input controller
     */
    public AnalogInputEx(AnalogInputController controller, int channel) {
        super(controller, channel);
    }
}
