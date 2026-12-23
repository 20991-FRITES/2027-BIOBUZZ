package org.firstinspires.ftc.teamcode.utils.mock

import com.qualcomm.robotcore.hardware.Gamepad
import com.qualcomm.robotcore.hardware.I2cDeviceSynchSimple
import com.qualcomm.robotcore.hardware.configuration.annotations.DeviceProperties
import com.qualcomm.robotcore.hardware.configuration.annotations.I2cDeviceType
import kotlin.math.*
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D
import org.firstinspires.ftc.teamcode.modules.sensor.GoBildaPinpointDriver
import org.firstinspires.ftc.teamcode.utils.TelemetryHandler

@I2cDeviceType
@DeviceProperties(
    name = "goBILDA® Pinpoint Odometry Computer Mock",
    xmlTag = "goBILDAPinpointMock",
    description = "goBILDA® Pinpoint Odometry Computer Mock",
)
class GoBildaPinpointDriverMock(
    deviceClient: I2cDeviceSynchSimple,
    deviceClientIsOwned: Boolean,
) : GoBildaPinpointDriver(deviceClient, deviceClientIsOwned) {

    var mockX = 0.0
    var mockY = 0.0
    var mockHeading = 0.0

    var mockVelX = 0.0
    var mockVelY = 0.0
    var mockHeadingVelocity = 0.0

    var gamepadController: Gamepad? = null

    // Simulation configuration
    var maxLinearSpeed = 2000.0 // mm/s
    var maxAngularSpeed = 3.0 // rad/s

    var acceleration = 3000.0 // mm/s²
    var angularAcceleration = 6.0 // rad/s²

    var deadZone = 0.05

    private var lastUpdateTime = 0L

    override fun getPosX(): Double = mockX

    override fun getPosY(): Double = mockY

    override fun getHeading(): Double = mockHeading

    override fun getVelX(): Double = mockVelX

    override fun getVelY(): Double = mockVelY

    override fun getHeadingVelocity(): Double = mockHeadingVelocity

    override fun getPosition(): Pose2D =
        Pose2D(
            DistanceUnit.MM,
            mockX,
            mockY,
            AngleUnit.RADIANS,
            mockHeading,
        )

    override fun getVelocity(): Pose2D =
        Pose2D(
            DistanceUnit.MM,
            mockVelX,
            mockVelY,
            AngleUnit.RADIANS,
            mockHeadingVelocity,
        )

    override fun update() {
        val now = System.nanoTime()

        if (lastUpdateTime == 0L) {
            lastUpdateTime = now
            return
        }

        val dt = ((now - lastUpdateTime) / 1e9).coerceIn(0.0, 0.1)

        lastUpdateTime = now

        if (dt <= 0.0) return

        handleGamepad(dt)
    }

    fun associateGamepad(gamepad: Gamepad) {
        gamepadController = gamepad
        lastUpdateTime = 0L
    }

    private fun approach(
        current: Double,
        target: Double,
        maxChange: Double,
    ): Double {
        return when {
            current < target -> min(current + maxChange, target)
            current > target -> max(current - maxChange, target)
            else -> target
        }
    }

    private fun applyDeadZone(value: Double): Double {
        return if (abs(value) < deadZone) 0.0 else value
    }

    private fun handleGamepad(dt: Double) {
        val gamepad = gamepadController ?: return

        // Gamepad input
        val forward = applyDeadZone(gamepad.left_stick_y.toDouble())
        val strafe = applyDeadZone(gamepad.left_stick_x.toDouble())
        val rotation = -applyDeadZone(gamepad.right_stick_x.toDouble())

        // Desired robot-relative velocity
        val targetForward = forward * maxLinearSpeed
        val targetStrafe = strafe * maxLinearSpeed
        val targetRotation = rotation * maxAngularSpeed

        // Accelerate smoothly
        val localVelForward = mockVelX
        val localVelStrafe = mockVelY

        mockVelX =
            approach(
                localVelForward,
                targetForward,
                acceleration * dt,
            )

        mockVelY =
            approach(
                localVelStrafe,
                targetStrafe,
                acceleration * dt,
            )

        mockHeadingVelocity =
            approach(
                mockHeadingVelocity,
                targetRotation,
                angularAcceleration * dt,
            )

        // Convert robot-relative velocity to field-relative velocity
        val cosHeading = cos(mockHeading)
        val sinHeading = sin(mockHeading)

        val fieldVelX = mockVelX * cosHeading - mockVelY * sinHeading

        val fieldVelY = mockVelX * sinHeading + mockVelY * cosHeading

        // Integrate position
        mockX += fieldVelX * dt
        mockY += fieldVelY * dt

        // Integrate heading
        mockHeading += mockHeadingVelocity * dt

        // Normalize heading to [-PI, PI]
        mockHeading = ((mockHeading + PI) % (2 * PI) + 2 * PI) % (2 * PI) - PI

        TelemetryHandler.addData("MockX", mockX)
        TelemetryHandler.addData("MockY", mockY)
        TelemetryHandler.addData("MockHeading", mockHeading)

        TelemetryHandler.addData("MockVelX", mockVelX)
        TelemetryHandler.addData("MockVelY", mockVelY)
        TelemetryHandler.addData("MockAngularVel", mockHeadingVelocity)
    }
}
