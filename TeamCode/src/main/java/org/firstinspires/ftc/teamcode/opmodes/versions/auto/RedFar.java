package org.firstinspires.ftc.teamcode.opmodes.versions.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import org.firstinspires.ftc.teamcode.logic.Team;
import org.firstinspires.ftc.teamcode.opmodes.AutoOpModeFar;
import org.firstinspires.ftc.teamcode.opmodes.GroupConstants;

@SuppressWarnings("unused")
@Autonomous(
    name = GroupConstants.MAIN_MODES_GROUP + ": FAR Auto - RED Team",
    group = GroupConstants.MAIN_MODES_GROUP
)
public class RedFar extends AutoOpModeFar {
    public RedFar() { super(Team.RED); }
}
