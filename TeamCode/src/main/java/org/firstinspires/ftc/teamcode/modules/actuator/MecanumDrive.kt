package org.firstinspires.ftc.teamcode.modules.actuator

import com.qualcomm.robotcore.hardware.DcMotor
import org.firstinspires.ftc.teamcode.config.MovementConfig
import org.firstinspires.ftc.teamcode.utils.TelemetryHandler
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sign

class MecanumDrive(
    val frontLeft: DcMotor,
    val frontRight: DcMotor,
    val backLeft: DcMotor,
    val backRight: DcMotor,
) : RobotActuatorModule {
    val motorList = listOf(frontLeft, frontRight, backLeft, backRight)

    init {
        frontLeft.direction = MovementConfig.FRONT_LEFT_DIRECTION
        frontRight.direction = MovementConfig.FRONT_RIGHT_DIRECTION
        backLeft.direction = MovementConfig.BACK_LEFT_DIRECTION
        backRight.direction = MovementConfig.BACK_RIGHT_DIRECTION

        motorList.forEach {
            it.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
        }
    }

    fun move(forward: Double, strafe: Double, turnSpeed: Double) {
        val denominator = max(abs(forward) + abs(strafe) + abs(turnSpeed), 1.0)

        frontLeft.power += (forward - strafe - turnSpeed) / denominator
        frontRight.power += (forward + strafe + turnSpeed) / denominator
        backLeft.power += (forward + strafe - turnSpeed) / denominator
        backRight.power += (forward - strafe + turnSpeed) / denominator

        frontLeft.power *= MovementConfig.FRONT_LEFT_COEFF
        frontRight.power *= MovementConfig.FRONT_RIGHT_COEFF
        backLeft.power *= MovementConfig.BACK_LEFT_COEFF
        backRight.power *= MovementConfig.BACK_RIGHT_COEFF
    }

    /// Applies the computed motor powers to the motors, then resets them.
    override fun apply() {
        motorList.forEach {
            it.power = it.power.coerceIn(-1.0, 1.0)
        }

        TelemetryHandler.addLine("--- MECANUM DRIVE ---")
        TelemetryHandler.addData("Front Left", frontLeft.power)
        TelemetryHandler.addData("Front Right", frontRight.power)
        TelemetryHandler.addData("Back Left", backLeft.power)
        TelemetryHandler.addData("Back Right", backRight.power)

        reset()
    }

    fun isMoving(): Boolean {
        return max(
            max(abs(frontLeft.power), abs(frontRight.power)),
            max(abs(backLeft.power), abs(backRight.power))
        ) > 0.02
    }

    private fun reset() {
        motorList.forEach {
            it.power = 0.0
        }
    }

    override fun getCurrentState(): HashMap<String?, Any?> {
        return object : HashMap<String?, Any?>() {
            init {
                put("frontLeftPower", frontLeft.power)
                put("frontRightPower", frontRight.power)
                put("backLeftPower", backLeft.power)
                put("backRightPower", backRight.power)
            }
        }
    }
}