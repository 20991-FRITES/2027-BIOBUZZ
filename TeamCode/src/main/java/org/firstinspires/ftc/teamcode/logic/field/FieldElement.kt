package org.firstinspires.ftc.teamcode.logic.field;

import org.firstinspires.ftc.teamcode.utils.geometry.Distance;
import org.firstinspires.ftc.teamcode.utils.geometry.Position2D;

public class FieldElement {
    public final Position2D position;
    public final Distance width;
    public final Distance depth;
    public final Distance height;

    public FieldElement(Position2D position, Distance width, Distance depth, Distance height) {
        this.position = position;
        this.width = width;
        this.depth = depth;
        this.height = height;
    }

    public Distance halfWidth() { return width.divide(2); }

    public Distance halfDepth() { return depth.divide(2); }
}
