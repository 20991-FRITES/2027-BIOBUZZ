package org.firstinspires.ftc.teamcode.logic.action

import org.firstinspires.ftc.teamcode.modules.sensor.DistanceSensorMonitor
import org.firstinspires.ftc.teamcode.utils.TimeHelpers

/**
 * Waits until both the specified delay has passed AND the robot has at least 3 artifacts as
 * reported by the DistanceSensorMonitor. While waiting, the provided Runnable is executed each tick
 * (same behaviour as DelayAction).
 */
class WaitForArtifactsAction(
    delaySec: Double,
    doWhile: Runnable?,
    monitor: DistanceSensorMonitor?,
) : Action {
    private val delay = 0.0
    private val doWhile: Runnable? = null
    private val distanceSensorMonitor: DistanceSensorMonitor? = null

    private var start = -1.0

    init {
        throw UnsupportedOperationException("WaitForArtifactsAction is not yet implemented.")
        //        this.delay = delaySec;
        //        this.doWhile = doWhile;
        //        this.distanceSensorMonitor = monitor;
    }

    override fun run(): Boolean {
        if (start < 0) start = TimeHelpers.getRuntime()

        val timeDone = TimeHelpers.getRuntime() - start >= delay
        val hasThree =
            distanceSensorMonitor != null &&
                distanceSensorMonitor.getNumberOfArtifactsInRobot() >= 3

        val done = timeDone && hasThree
        if (!done && doWhile != null) doWhile.run()

        return done
    }
}
