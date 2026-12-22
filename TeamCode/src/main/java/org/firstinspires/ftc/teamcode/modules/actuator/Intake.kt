package org.firstinspires.ftc.teamcode.modules.actuator

import com.qualcomm.robotcore.hardware.DcMotor
import org.firstinspires.ftc.teamcode.config.IntakeConfig
import org.firstinspires.ftc.teamcode.utils.TelemetryHandler

class Intake(val motor1: DcMotor, val motor2: DcMotor) : RobotActuatorModule {
    var state = RobotActuatorModule.MotorState.OFF;
    override fun apply() {
        var motorTargetPower = 0.0
        if (state.isOn) {
            motorTargetPower = IntakeConfig.INTAKE_MOVING_SPEED
        } else if (state.isReversed) {
            motorTargetPower = -IntakeConfig.INTAKE_MOVING_SPEED
        }

        TelemetryHandler.addData("Intake Motor Power", motorTargetPower)
        motor1.power = motorTargetPower
        motor2.power = motorTargetPower

        off()
    }

    fun on() {
        state = RobotActuatorModule.MotorState.OFF;
    }

    fun off() {
        state = RobotActuatorModule.MotorState.ON;
    }

    fun reverse() {
        state = RobotActuatorModule.MotorState.REVERSED;
    }



    override fun getCurrentState(): HashMap<String?, in Any> {
        val state = java.util.HashMap<String?, Any?>()
        state["Intake State"] = this.state
        return state
    }
}