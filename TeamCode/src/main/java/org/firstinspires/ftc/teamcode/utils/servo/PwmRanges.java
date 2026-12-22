package org.firstinspires.ftc.teamcode.utils.servo;

import static com.qualcomm.robotcore.hardware.PwmControl.PwmRange.usPulseLowerDefault;
import static com.qualcomm.robotcore.hardware.PwmControl.PwmRange.usPulseUpperDefault;

import com.qualcomm.robotcore.hardware.PwmControl;

public class PwmRanges {
    public final static PwmControl.PwmRange defaultRange =
        new PwmControl.PwmRange(usPulseLowerDefault, usPulseUpperDefault);
    public final static PwmControl.PwmRange fullRange = new PwmControl.PwmRange(500, 2500);
}
