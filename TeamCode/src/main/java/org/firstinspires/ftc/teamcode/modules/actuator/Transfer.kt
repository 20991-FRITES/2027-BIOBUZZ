package org.firstinspires.ftc.teamcode.modules.actuator

import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorSimple
import org.firstinspires.ftc.teamcode.config.TransferConfig
import org.firstinspires.ftc.teamcode.modules.actuator.RobotActuatorModule.MotorState

class Transfer(private val motor: DcMotor) : RobotActuatorModule {
    private var motorState = MotorState.OFF

    init {
        this.motor.direction = DcMotorSimple.Direction.FORWARD
        this.motor.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
    }

    override fun apply() {
        var servoTargetPower = 0.0
        if (motorState.isOn) servoTargetPower = TransferConfig.MOVING_SPEED

        motor.power = servoTargetPower
    }

    /// Turn transfer motor off.
    fun off() {
        motorState = MotorState.OFF
    }

    /// Turn transfer motor on.
    fun on() {
        motorState = MotorState.ON
    }

    override fun getCurrentState(): HashMap<String?, Any?> {
        val state = HashMap<String?, Any?>()
        state["Transfer State"] = motorState
        return state
    }
}
