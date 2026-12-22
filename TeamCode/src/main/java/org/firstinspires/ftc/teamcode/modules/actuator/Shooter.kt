package org.firstinspires.ftc.teamcode.modules.actuator

import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorEx
import com.qualcomm.robotcore.hardware.DcMotorSimple
import com.qualcomm.robotcore.hardware.Servo
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit
import org.firstinspires.ftc.teamcode.config.ShooterConfig
import org.firstinspires.ftc.teamcode.utils.TelemetryHandler
import org.firstinspires.ftc.teamcode.utils.geometry.Angle
import org.firstinspires.ftc.teamcode.utils.geometry.Distance
import org.firstinspires.ftc.teamcode.utils.pidfl.PIDFLControllerMotor
import org.firstinspires.ftc.teamcode.hardware.servo.GBStandardServo
import kotlin.math.abs

open class Shooter(private val motor: DcMotorEx, private val hoodServo: GBStandardServo) :
    RobotActuatorModule {
    private val motorPIDController: PIDFLControllerMotor

    private var motorTargetVelocity = 0.0
    private var hoodTargetPosition = ShooterConfig.HOOD_RESET_POSITION

    private var isRunning = false

    init {
        // Without encoders is important to prevent the library from adding an extra
        // PID over ours
        this.motor.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        this.motor.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.FLOAT

        this.motor.direction = DcMotorSimple.Direction.FORWARD
        this.hoodServo.direction = Servo.Direction.FORWARD

        this.motorPIDController =
            PIDFLControllerMotor(
                motor,
                ShooterConfig.FLYWHEEL_MAX_VELOCITY,
                ShooterConfig.FLYWHEEL_PID
            )
    }

    override fun apply() {
        var motorVel = 0.0
        var hoodPos = ShooterConfig.HOOD_RESET_POSITION

        if (isRunning) {
            motorVel = motorTargetVelocity
            hoodPos = hoodTargetPosition
        }

        motor.power = motorPIDController.get(motorVel)
        hoodServo.setPosition(hoodPos)
        TelemetryHandler.addData(
            "Shooter motor velocity/target",
            velocity().toString() + "/" + motorVel
        )
        TelemetryHandler.addData(
            "Shooter hood position/target", hoodServo.getPosition().toString() + "/" + hoodPos
        )
    }

    fun toggle() {
        isRunning = !isRunning
    }

    fun on() {
        isRunning = true
    }

    fun off() {
        isRunning = false
    }

    protected fun setTargetVelocity(value: Double) {
        motorTargetVelocity = value
    }

    /** Sets the target position for the hood servo based on the desired exit angle.  */
    protected fun setHoodTargetExitAngle(exitAngle: Angle) {
        var exitAngle = exitAngle
        if (exitAngle.toDegrees() > ShooterConfig.HOOD_RESET_ANGLE.toDegrees()) exitAngle =
            ShooterConfig.HOOD_RESET_ANGLE
        if (exitAngle.toDegrees() < ShooterConfig.HOOD_MIN_ANGLE.toDegrees()) exitAngle =
            ShooterConfig.HOOD_MIN_ANGLE

        TelemetryHandler.addData("Target hood angle", exitAngle)

        val delta = ShooterConfig.HOOD_RESET_ANGLE.subtract(exitAngle)
        val range = ShooterConfig.HOOD_SERVO_RANGE.multiply(ShooterConfig.SERVO_TO_HOOD_RATIO)
        val target = ShooterConfig.HOOD_RESET_POSITION - delta.ratio(range)
        require(target in 0.0..1.0) { "Illegal hood position: $target for exit angle: $exitAngle" }

        hoodTargetPosition = target
    }

    /// Update motor power using a value interpolated from target distance, and hood position to
    /// achieve a `hoodTargetAngle` ball exit angle.
    open fun update(horizontalShootingDistance: Distance, hoodTargetAngle: Angle) {
        setTargetVelocity(computeVelocity(horizontalShootingDistance))
        setHoodTargetExitAngle(hoodTargetAngle)
    }

    protected fun velocity(): Double {
        return motor.getVelocity()
    }

    protected fun targetVelocity(): Double {
        return motorTargetVelocity
    }

    protected fun targetHoodPosition(): Double {
        return hoodTargetPosition
    }

    val isReadyToShoot: Boolean
        get() {
            // TODO: hoodServo.getPosition() is probably meaningless
            val hoodError =
                abs(hoodServo.getPosition() - hoodTargetPosition)
            return (isRunning
                    and motorPIDController.isStableAtTarget(
                ShooterConfig.FLYWHEEL_ERROR_MARGIN,
                ShooterConfig.FLYWHEEL_STABLE_THRESHOLD
            ))
                    && hoodError <= ShooterConfig.HOOD_ERROR_MARGIN
        }

    protected fun computeVelocity(horizontalShootingDistance: Distance): Double {
        // Calibrated from the following data in (shooting distance meters, motor
        // velocity): 1.345 -> 1240 1.826 -> 1360 2.640 -> 1490 3.181 -> 1580 3.886
        // -> 1710 Uses a quartic regression to interpolate between these values.

        val d = horizontalShootingDistance.getValue(DistanceUnit.METER)

        //        return -14.0845 * d * d * d * d
        //                + 167.08063 * d * d * d
        //                - 717.12718 * d * d
        //                + 1483.50937 * d
        //                + 181.54309;
        return -8.3333 * d * d + 237.5 * d + 833.333

        // 1.179 m=0.7166650811379262=1100.0
    }

    override fun getCurrentState(): java.util.HashMap<String?, in Any>? {
        val state =
            java.util.HashMap<String?, Any?>()
        state["motorTargetVelocity"] = motorTargetVelocity
        state["hoodTargetPosition"] = hoodTargetPosition
        state["isRunning"] = isRunning
        return state
    }
}
