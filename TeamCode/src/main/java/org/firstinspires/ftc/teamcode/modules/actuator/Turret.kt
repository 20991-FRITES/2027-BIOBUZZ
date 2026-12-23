package org.firstinspires.ftc.teamcode.modules.actuator

import com.qualcomm.robotcore.hardware.AnalogInput
import org.firstinspires.ftc.teamcode.config.TurretConfig
import org.firstinspires.ftc.teamcode.hardware.servo.AxonMini
import org.firstinspires.ftc.teamcode.utils.geometry.Angle

class Turret(
    val servo1: AxonMini,
    val servo2: AxonMini,
    val servo1encoder: AnalogInput,
    val servo2encoder: AnalogInput,
) : RobotActuatorModule {
    public var targetAngle: Angle = Angle.fromDegrees(0.0)
    private var relativeAngle: Angle =
        Angle.fromDegrees(0.0) // angle from 0, in [minBound, maxBound]

    override fun apply() {
        val maxTravel = 180.0 + TurretConfig.MAX_OVERFLOW.toDegrees()
        val current = relativeAngle.toUnnormalizedDegrees()

        // Normalize requested orientation to [0, 360)
        val desired =
            targetAngle
                .normalize(
                    Angle.fromDegrees(0.0),
                    Angle.fromDegrees(360.0),
                )
                .toDegrees()

        // All possible positions (2)
        val candidates =
            listOf(
                desired,
                desired - 360.0,
            )

        // Remove unreachable positions (?)
        val reachable = candidates.filter {
            it >= -maxTravel && it <= maxTravel
        }

        // Move to closest
        if (reachable.isNotEmpty()) {
            val next = reachable.minBy {
                kotlin.math.abs(it - current)
            }

            relativeAngle = Angle.fromDegrees(next)
        }

        goToAngleServo(relativeAngle, servo1)
        goToAngleServo(relativeAngle, servo2)
    }

    fun getRealAngle(): Angle {
        return getServoPosition(servo1encoder).add(getServoPosition(servo2encoder)).divide(2.0)
    }

    fun getServoPosition(encoder: AnalogInput): Angle {
        return Angle.fromDegrees(360.0)
            .multiply((encoder.voltage / encoder.maxVoltage) - TurretConfig.DEFAULT_SERVO_POS)
            .multiply(TurretConfig.SERVO_TO_TURRET_RATIO)
    }

    fun goToAngleServo(a: Angle, servo: AxonMini) {
        servo.setPosition(a.divide(TurretConfig.SERVO_TO_TURRET_RATIO))
    }

    fun powerOffServos() {
        servo1.setPwmDisable()
        servo2.setPwmDisable()
    }

    override fun getCurrentState(): HashMap<String?, in Any> {
        val state = HashMap<String?, Any?>()
        state["Turret target angle"] = targetAngle.toString(false)
        state["Turret current angle"] = getRealAngle().toString(false)
        return state
    }
}
