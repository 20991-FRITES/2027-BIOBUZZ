package org.firstinspires.ftc.teamcode.opmodes.versions.manual;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.logic.Team;
import org.firstinspires.ftc.teamcode.opmodes.GroupConstants;
import org.firstinspires.ftc.teamcode.opmodes.ManualOpMode;

@SuppressWarnings("unused")
@TeleOp(
    name = GroupConstants.MAIN_MODES_GROUP + ": Normal Manual - RED Team",
    group = GroupConstants.MAIN_MODES_GROUP
)
public class Red extends ManualOpMode {
    public Red() { super(Team.RED, false); }
}
