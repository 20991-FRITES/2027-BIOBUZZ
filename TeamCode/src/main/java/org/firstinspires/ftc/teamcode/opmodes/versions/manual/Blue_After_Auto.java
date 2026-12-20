package org.firstinspires.ftc.teamcode.opmodes.versions.manual;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.logic.Team;
import org.firstinspires.ftc.teamcode.opmodes.GroupConstants;
import org.firstinspires.ftc.teamcode.opmodes.ManualOpMode;

@SuppressWarnings("unused")
@TeleOp(
    name = GroupConstants.MAIN_MODES_GROUP + ": Normal Manual After Auto - BLUE Team",
    group = GroupConstants.MAIN_MODES_GROUP
)
public class Blue_After_Auto extends ManualOpMode {
    public Blue_After_Auto() { super(Team.BLUE, true); }
}
