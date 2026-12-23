package org.firstinspires.ftc.teamcode.modules.actuator

import com.qualcomm.robotcore.hardware.DcMotor
import kotlin.math.abs
import kotlin.math.max
import org.firstinspires.ftc.teamcode.config.MovementConfig
import org.firstinspires.ftc.teamcode.utils.TelemetryHandler

class MecanumDrive(
    private val frontLeft: DcMotor,
    private val frontRight: DcMotor,
    private val backLeft: DcMotor,
    private val backRight: DcMotor,
) : RobotActuatorModule {
    private var frontLeftPower = 0.0
    private var frontRightPower = 0.0
    private var backLeftPower = 0.0
    private var backRightPower = 0.0

    init {
        frontLeft.direction = MovementConfig.FRONT_LEFT_DIRECTION
        frontRight.direction = MovementConfig.FRONT_RIGHT_DIRECTION
        backLeft.direction = MovementConfig.BACK_LEFT_DIRECTION
        backRight.direction = MovementConfig.BACK_RIGHT_DIRECTION

        val zeroBehavior = DcMotor.ZeroPowerBehavior.BRAKE
        frontLeft.zeroPowerBehavior = zeroBehavior
        frontRight.zeroPowerBehavior = zeroBehavior
        backLeft.zeroPowerBehavior = zeroBehavior
        backRight.zeroPowerBehavior = zeroBehavior
    }

    fun move(forward: Double, strafe: Double, turnSpeed: Double) {
        val denominator = max(abs(forward) + abs(strafe) + abs(turnSpeed), 1.0)

        frontLeftPower += (forward - strafe - turnSpeed) / denominator
        frontRightPower += (forward + strafe + turnSpeed) / denominator
        backLeftPower += (forward + strafe - turnSpeed) / denominator
        backRightPower += (forward - strafe + turnSpeed) / denominator
    }

    /// Applies the computed motor powers to the motors, then resets them.
    override fun apply() {
        frontLeft.power = frontLeftPower.coerceIn(-1.0, 1.0)
        frontRight.power = frontRightPower.coerceIn(-1.0, 1.0)
        backLeft.power = backLeftPower.coerceIn(-1.0, 1.0)
        backRight.power = backRightPower.coerceIn(-1.0, 1.0)

        TelemetryHandler.addLine("--- MECANUM DRIVE ---")
        TelemetryHandler.addData("Front Left", frontLeft.power)
        TelemetryHandler.addData("Front Right", frontRight.power)
        TelemetryHandler.addData("Back Left", backLeft.power)
        TelemetryHandler.addData("Back Right", backRight.power)

        reset()
    }

    fun isMoving(): Boolean {
        return maxOf(frontLeftPower, frontRightPower, backLeftPower, backRightPower) > 0.02
    }

    private fun reset() {
        frontLeftPower = 0.0
        frontRightPower = 0.0
        backLeftPower = 0.0
        backRightPower = 0.0
    }

    override fun getCurrentState(): HashMap<String?, Any?> =
        hashMapOf(
            "frontLeftPower" to frontLeft.power,
            "frontRightPower" to frontRight.power,
            "backLeftPower" to backLeft.power,
            "backRightPower" to backRight.power,
        )
}
