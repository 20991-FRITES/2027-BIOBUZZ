package org.firstinspires.ftc.teamcode.logic.action

import org.firstinspires.ftc.teamcode.utils.TimeHelpers

class DelayAction(private val delay: Double, private val doWhile: Runnable) : Action {
    private var start = -1.0

    override fun run(): Boolean {
        if (start < 0) start = TimeHelpers.getRuntime()

        val done = TimeHelpers.getRuntime() - start >= delay
        if (!done) doWhile.run()
        return done
    }
}
