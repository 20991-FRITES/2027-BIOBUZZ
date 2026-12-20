package org.firstinspires.ftc.teamcode.opmodes.versions.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import org.firstinspires.ftc.teamcode.logic.Team;
import org.firstinspires.ftc.teamcode.opmodes.AutoOpMode;
import org.firstinspires.ftc.teamcode.opmodes.GroupConstants;

@SuppressWarnings("unused")
@Autonomous(
    name = GroupConstants.MAIN_MODES_GROUP + ": Normal Auto - BLUE Team",
    group = GroupConstants.MAIN_MODES_GROUP
)
public class Blue extends AutoOpMode {
    public Blue() { super(Team.BLUE); }
}
