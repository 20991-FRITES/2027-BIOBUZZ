package org.firstinspires.ftc.teamcode.modules.actuator

import com.qualcomm.robotcore.hardware.AnalogInput
import org.firstinspires.ftc.teamcode.config.TurretConfig
import org.firstinspires.ftc.teamcode.hardware.servo.AxonMini
import org.firstinspires.ftc.teamcode.utils.TelemetryHandler
import org.firstinspires.ftc.teamcode.utils.geometry.Angle

class Turret(
    val servo1: AxonMini,
    val servo2: AxonMini,
    val servo1encoder: AnalogInput,
    val servo2encoder: AnalogInput,
) : RobotActuatorModule {
    private var targetAngle: Angle = Angle.fromDegrees(0.0)

    private fun totalRange(): Angle = servo1.range.multiply(TurretConfig.SERVO_TO_TURRET_RATIO)

    private fun amplitude(): Angle = totalRange().divide(2.0)

    override fun apply() {
        val pos = TurretConfig.DEFAULT_SERVO_POS + targetAngle.ratio(totalRange())
        servo1.setPosition(pos)
        servo2.setPosition(pos)

        TelemetryHandler.addData("Set pos", pos)
        TelemetryHandler.addData("Turret target angle", targetAngle.toString(false))
        TelemetryHandler.addData("Turret current angle", getCurrentAngle().toString(false))
    }

    fun setTargetAngle(angle: Angle) {
        val curr = getCurrentAngle()
        val delta = angle.subtract(curr).normalize()

        var target = curr.add(delta)
        if (target.geq(amplitude())) {
            target = target.subtract(Angle.fromDegrees(360.0))
        } else if (target.leq(amplitude().negate())) {
            target = target.add(Angle.fromDegrees(360.0))
        }

        targetAngle = target
    }

    /** The angle the turret points toward, relative to the robot. */
    fun getCurrentAngle(): Angle {
        val angle1 = getEncoderAngle(servo1encoder)
        val angle2 = getEncoderAngle(servo2encoder)

        // Avoid flip when angle1 and angle2 are far apart (shouldn't happen)
        val delta = angle2.subtract(angle1).normalize()
        return angle1.add(delta.divide(2.0))
    }

    private fun getEncoderAngle(encoder: AnalogInput): Angle {
        val pos = encoder.voltage / encoder.maxVoltage
        return Angle.fromDegrees(360.0)
            .multiply(pos - TurretConfig.DEFAULT_SERVO_POS)
            .multiply(TurretConfig.SERVO_TO_TURRET_RATIO)
    }

    fun powerOffServos() {
        servo1.setPwmDisable()
        servo2.setPwmDisable()
    }

    override fun getCurrentState(): HashMap<String?, in Any> {
        val state = HashMap<String?, Any?>()
        state["Turret target angle"] = targetAngle.toString(false)
        state["Turret current angle"] = getCurrentAngle().toString(false)
        return state
    }
}
