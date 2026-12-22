package org.firstinspires.ftc.teamcode.logic.field

import org.firstinspires.ftc.teamcode.utils.geometry.Distance
import org.firstinspires.ftc.teamcode.utils.geometry.Position2D

class FieldElement(
    val position: Position2D?,
    val width: Distance,
    val depth: Distance,
    val height: Distance?
) {
    fun halfWidth(): Distance? {
        return width.divide(2.0)
    }

    fun halfDepth(): Distance? {
        return depth.divide(2.0)
    }
}
