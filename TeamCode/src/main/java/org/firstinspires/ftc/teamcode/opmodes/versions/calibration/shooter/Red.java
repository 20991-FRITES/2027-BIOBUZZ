package org.firstinspires.ftc.teamcode.opmodes.versions.calibration.shooter;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.logic.Team;
import org.firstinspires.ftc.teamcode.opmodes.GroupConstants;
import org.firstinspires.ftc.teamcode.opmodes.ShooterCalibrationOpMode;

@SuppressWarnings("unused")
@TeleOp(
    name = GroupConstants.CALIBRATION_MODES_GROUP + ": Shooter Calibration - RED Team",
    group = GroupConstants.CALIBRATION_MODES_GROUP
)
public class Red extends ShooterCalibrationOpMode {
    public Red() { super(Team.RED); }
}
