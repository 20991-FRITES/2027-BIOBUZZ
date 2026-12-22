package org.firstinspires.ftc.teamcode.logic.action

/**
 * Runs a sequence of Actions in order, waiting for each to complete.
 */
class ActionSequence(vararg actions: Action) : Action {
    private val actions = actions.toMutableList()
    private var currentActionIndex = 0

    fun addAction(action: Action) {
        actions.add(action)
    }

    override fun run(): Boolean {
        if (currentActionIndex >= actions.size) return true

        if (actions[currentActionIndex].run()) {
            currentActionIndex++
        }

        return currentActionIndex >= actions.size
    }
}