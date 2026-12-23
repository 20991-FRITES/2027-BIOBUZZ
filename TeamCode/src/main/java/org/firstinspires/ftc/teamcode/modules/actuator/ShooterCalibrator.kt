package org.firstinspires.ftc.teamcode.modules.actuator

import com.qualcomm.robotcore.hardware.DcMotorEx
import org.firstinspires.ftc.teamcode.config.ShooterConfig
import org.firstinspires.ftc.teamcode.hardware.servo.GBStandardServo
import org.firstinspires.ftc.teamcode.utils.TelemetryHandler
import org.firstinspires.ftc.teamcode.utils.geometry.Angle
import org.firstinspires.ftc.teamcode.utils.geometry.Distance

class ShooterCalibrator(motor: DcMotorEx, hoodServo: GBStandardServo) : Shooter(motor, hoodServo) {
    private val savedCalibrationData: MutableMap<Distance, Pair<Double, Double>> = HashMap()
    private var lastCalibratedDistance: Distance? = null

    override fun update(horizontalShootingDistance: Distance, hoodTargetAngle: Angle) {
        setHoodTargetExitAngle(hoodTargetAngle)
    }

    fun speedup() {
        setTargetVelocity(targetVelocity() + ShooterConfig.CALIBRATION_SPEED_CHANGE_OFFSET)
    }

    fun fastSpeedup() {
        setTargetVelocity(targetVelocity() + 2 * ShooterConfig.CALIBRATION_SPEED_CHANGE_OFFSET)
    }

    fun slowdown() {
        setTargetVelocity(targetVelocity() - ShooterConfig.CALIBRATION_SPEED_CHANGE_OFFSET)
    }

    fun fastSlowdown() {
        setTargetVelocity(targetVelocity() - 2 * ShooterConfig.CALIBRATION_SPEED_CHANGE_OFFSET)
    }

    fun saveCurrentCalibrationData(target2dDistance: Distance) {
        lastCalibratedDistance = target2dDistance
        savedCalibrationData[target2dDistance] = Pair(targetHoodPosition(), targetVelocity())
    }

    fun clearLastCalibrationData() {
        if (lastCalibratedDistance != null) {
            savedCalibrationData.remove(lastCalibratedDistance)
            lastCalibratedDistance = null // Reset tracker after clearing
        }
    }

    fun printCalibrationData() {
        TelemetryHandler.addLine("--- Saved Calibration Data ---")
        TelemetryHandler.addData("Values", savedCalibrationData.toString())
    }
}
