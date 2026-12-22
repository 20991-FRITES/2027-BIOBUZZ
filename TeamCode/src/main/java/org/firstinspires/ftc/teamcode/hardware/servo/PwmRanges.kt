package org.firstinspires.ftc.teamcode.hardware.servo

import com.qualcomm.robotcore.hardware.PwmControl.PwmRange

object PwmRanges {
    val defaultRange: PwmRange =
        PwmRange(PwmRange.usPulseLowerDefault, PwmRange.usPulseUpperDefault)
    val fullRange: PwmRange = PwmRange(500.0, 2500.0)
}
