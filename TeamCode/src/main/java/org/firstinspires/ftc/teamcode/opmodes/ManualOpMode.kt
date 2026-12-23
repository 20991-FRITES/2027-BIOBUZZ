package org.firstinspires.ftc.teamcode.opmodes

import com.qualcomm.robotcore.hardware.Gamepad
import org.firstinspires.ftc.teamcode.config.ManualOpModeMappings
import org.firstinspires.ftc.teamcode.logic.Movement
import org.firstinspires.ftc.teamcode.logic.Team
import org.firstinspires.ftc.teamcode.modules.sensor.GamepadController.ButtonMapping
import org.firstinspires.ftc.teamcode.utils.TelemetryHandler
import org.firstinspires.ftc.teamcode.utils.geometry.Angle

open class ManualOpMode : OpModeBase {
    var isChildMode: Boolean = false

    constructor(team: Team?, isAfterAuto: Boolean) : super(team, false, !isAfterAuto)

    constructor(
        team: Team?,
        isAfterAuto: Boolean,
        isChildMode: Boolean,
    ) : super(
        team,
        false,
        !isAfterAuto,
    ) {
        this.isChildMode = isChildMode
    }

    override fun runOpMode() {
        initialize()

        waitForStart()

        runStart()

        var prevTime: Double = runtime.milliseconds()
        while (opModeIsActive()) {
            // Consistent step duration for better PIDs
            var time: Double = runtime.milliseconds()
            TelemetryHandler.addData("Delta time", time - prevTime)
            while (time - prevTime < 35) {
                time = runtime.milliseconds()
            }
            prevTime = time

            runStep()
        }

        runStop()
    }

    private fun runStep() {
        update()

        executeActions()

        apply()
        log()
    }

    private fun executeActions() {
        if (isPressActive(ManualOpModeMappings.RESET_ROBOT_POSE)) robotPosition.resetPose()

        handleMovement()
        handleMacros()

        handleIntake()

        // After intake handling: the driver should never be allowed to override the shooting
        // behavior, to ensure consistency.
        handleShooting()

        // At the very end to ensure it uses the latest information, after modifications have
        // occurred.
        handleDriverIndicators()
    }

    private fun handleMovement() {
        if (isPressActive(ManualOpModeMappings.SUPER_SLOW_MODE_TOGGLE)) move.toggleSuperSlow()
        if (isPressActive(ManualOpModeMappings.DRIVE_MODE_TOGGLE)) move.toggleMovementMode()
        if (isPressActive(ManualOpModeMappings.LOCK_TOWARDS_SHOOT_TOGGLE))
            move.toggleLockTowardsGoal()

        move.joystickTranslate(
            gamepadController.gamepad,
            isPressActive(ManualOpModeMappings.SLOW_MOVE),
        )

        if (isPressActive(ManualOpModeMappings.LOCK_TOWARDS_SHOOT) && !move.lockingTowardsGoal())
            move.turnTowardsHeading(
                shotCalculator.shotAngle,
            )
        else move.rotate(gamepadController.gamepad, isPressActive(ManualOpModeMappings.SLOW_TURN))
    }

    private fun handleMacros() {
        if (isPressActive(ManualOpModeMappings.MOVE_TO_LEFT_SHOOTING_SPOT))
            move.initMacro(Movement.Macro.MOVE_TO_SHOOT_LEFT)
        else if (isPressActive(ManualOpModeMappings.MOVE_TO_RIGHT_SHOOTING_SPOT))
            move.initMacro(
                Movement.Macro.MOVE_TO_SHOOT_RIGHT,
            )
        else if (isPressActive(ManualOpModeMappings.MOVE_TO_PARKING_SPOT)) {
            move.initMacro(Movement.Macro.MOVE_TO_PARK)
            shooter.off()
        }

        if (move.isMoving) move.stopMacro()
        move.executeActiveMacro()
    }

    private fun handleShooting() {
        if (isPressActive(ManualOpModeMappings.SHOOTER_ON_OFF_TOGGLE)) shooter.toggle()

        var allowedToShoot = true
        if (isChildMode) {
            val threshold = Angle.fromDegrees(15.0)
            val angle = robotPosition.getPosition().angleTo(shotCalculator.targetGoalPos())
            val angleDiff = angle.subtract(robotPosition.getHeading())
            if (!angleDiff.abs().leq(threshold)) // TODO: broken logic
             allowedToShoot = false
        }

        // Make sure the shooter reached its target velocity
        if (
            allowedToShoot &&
                ((isPressActive(ManualOpModeMappings.SHOOT) && shooter.isReadyToShoot()) ||
                    (isPressActive(ManualOpModeMappings.FORCE_SHOOT) && !isChildMode))
        ) {
            shotHandler.shootContinue()
            intake.on()
        } else {
            shotHandler.shootDontContinue()

            if (isPressActive(ManualOpModeMappings.SHOOT))
                gamepadController.rumble(30) // Shooter isn't ready
            else shotHandler.shootReset()
        }
    }

    private fun handleIntake() {
        if (isPressActive(ManualOpModeMappings.INTAKE_ON)) intake.on()
        if (isPressActive(ManualOpModeMappings.INTAKE_REVERSE)) intake.reverse()
    }

    private fun handleDriverIndicators() {
        if (shooter.isReadyToShoot()) gamepadController.ledGreen(Gamepad.LED_DURATION_CONTINUOUS)
        else gamepadController.ledRed(Gamepad.LED_DURATION_CONTINUOUS)
    }

    /** Returns true if the button mapping is active based on its press type. */
    private fun isPressActive(mapping: ButtonMapping): Boolean {
        return gamepadController.isPressActive(mapping)
    }
}
