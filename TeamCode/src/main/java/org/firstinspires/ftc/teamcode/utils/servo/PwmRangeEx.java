package org.firstinspires.ftc.teamcode.utils.servo;

import com.qualcomm.robotcore.hardware.PwmControl;

public class PwmRangeEx extends PwmControl.PwmRange {
    public PwmRangeEx(double usPulseLower, double usPulseUpper) {
        super(usPulseLower, usPulseUpper);
    }

    public final static PwmControl.PwmRange defaultRange =
        new PwmControl.PwmRange(usPulseLowerDefault, usPulseUpperDefault);
    public final static PwmControl.PwmRange fullRange = new PwmControl.PwmRange(500, 2500);
}
