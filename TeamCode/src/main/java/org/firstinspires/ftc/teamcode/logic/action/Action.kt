package org.firstinspires.ftc.teamcode.logic.action

fun interface Action {
    /**
     * Runs the action. Returns true if the action is complete, false otherwise.
     */
    fun run(): Boolean
}
