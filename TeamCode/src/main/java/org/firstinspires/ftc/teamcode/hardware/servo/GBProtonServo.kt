package org.firstinspires.ftc.teamcode.hardware.servo

import com.qualcomm.robotcore.hardware.ServoControllerEx
import com.qualcomm.robotcore.hardware.configuration.ServoFlavor
import com.qualcomm.robotcore.hardware.configuration.annotations.DeviceProperties
import com.qualcomm.robotcore.hardware.configuration.annotations.ServoType
import com.qualcomm.robotcore.hardware.configuration.typecontainers.ServoConfigurationType
import org.firstinspires.ftc.teamcode.utils.geometry.Angle

@ServoType(flavor = ServoFlavor.CUSTOM, xmlTag = "gbProton")
@DeviceProperties(name = "GB Proton Servo", xmlTag = "gbProton", defaultDevice = false)
class GBProtonServo(controller: ServoControllerEx?, portNumber: Int) :
    ServoBase(
        controller,
        portNumber,
        ServoConfigurationType.getStandardServoType(),
        PwmRanges.defaultRange,
        Angle.fromDegrees(189.0),
    )
