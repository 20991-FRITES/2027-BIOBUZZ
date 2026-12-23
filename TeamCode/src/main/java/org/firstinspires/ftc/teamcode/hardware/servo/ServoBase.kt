package org.firstinspires.ftc.teamcode.hardware.servo

import com.qualcomm.robotcore.hardware.PwmControl.PwmRange
import com.qualcomm.robotcore.hardware.ServoControllerEx
import com.qualcomm.robotcore.hardware.ServoImplEx
import com.qualcomm.robotcore.hardware.configuration.typecontainers.ServoConfigurationType
import org.firstinspires.ftc.teamcode.utils.geometry.Angle

open class ServoBase(
    servoController: ServoControllerEx?,
    portNumber: Int,
    servoType: ServoConfigurationType,
    pwmRange: PwmRange?,
    range: Angle,
) : ServoImplEx(servoController, portNumber, servoType) {
    private val range: Angle

    init {
        this.setPwmRange(pwmRange)
        this.range = range
    }

    open fun setPosition(angle: Angle) {
        val normalized = angle.normalize(Angle.fromDegrees(0.0), Angle.fromDegrees(360.0))
        val ratio = Math.clamp(normalized.ratio(range), 0.0, 1.0)
        super.setPosition(ratio)
    }
}
