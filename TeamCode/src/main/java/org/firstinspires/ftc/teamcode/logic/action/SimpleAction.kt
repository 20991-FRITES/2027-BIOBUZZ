package org.firstinspires.ftc.teamcode.logic.action

class SimpleAction(private val fn: Runnable) : Action {
    override fun run(): Boolean {
        fn.run()
        return true // Action is complete after one run
    }
}
