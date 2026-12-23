package org.firstinspires.ftc.teamcode.hardware.servo

import com.qualcomm.robotcore.hardware.ServoControllerEx
import com.qualcomm.robotcore.hardware.configuration.ServoFlavor
import com.qualcomm.robotcore.hardware.configuration.annotations.DeviceProperties
import com.qualcomm.robotcore.hardware.configuration.annotations.ServoType
import com.qualcomm.robotcore.hardware.configuration.typecontainers.ServoConfigurationType
import org.firstinspires.ftc.teamcode.utils.geometry.Angle

@ServoType(
    flavor = ServoFlavor.CUSTOM,
    usPulseLower = 500.0,
    usPulseUpper = 2500.0,
    xmlTag = "GbLedPWM",
)
@DeviceProperties(
    name = "GB RGB Indicator Light (PWM Controlled)",
    xmlTag = "GbLedPWM",
    defaultDevice = false,
)
class GBLedPWM(
    controller: ServoControllerEx,
    portNumber: Int,
) :
    ServoBase(
        controller,
        portNumber,
        ServoConfigurationType.getStandardServoType(),
        PwmRanges.fullRange,
        Angle.fromDegrees(350.0),
    ) {
    fun setColor(color: COLOR) {
        setPosition(color.pos)
    }

    enum class COLOR(val pos: Double) {
        OFF(0.0),
        RED(0.277),
        ORANGE(0.333),
        YELLOW(0.388),
        SAGE(0.444),
        GREEN(0.5),
        AZURE(0.555),
        BLUE(0.611),
        INDIGO(0.666),
        VIOLET(0.722),
        WHITE(1.0),
    }
}
