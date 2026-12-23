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
    xmlTag = "AxonMini",
)
@DeviceProperties(name = "Axon MINI Servo MK2", xmlTag = "AxonMiniServo", defaultDevice = false)
open class AxonMini(controller: ServoControllerEx?, portNumber: Int) :
    ServoBase(
        controller,
        portNumber,
        ServoConfigurationType.getStandardServoType(),
        PwmRanges.fullRange,
        Angle.fromDegrees(350.0),
    )
