package org.firstinspires.ftc.teamcode.opmodes.debug;

import org.firstinspires.ftc.teamcode.logic.Team;
import org.firstinspires.ftc.teamcode.opmodes.OpModeBase;
import org.firstinspires.ftc.teamcode.pedropathing.RobotLocalizer;
import org.firstinspires.ftc.teamcode.utils.TelemetryHandler;
import org.firstinspires.ftc.teamcode.utils.geometry.Angle;

/*@TeleOp(
    name = GroupConstants.DEBUGGER_MODES_GROUP + ": RobotLocalizer",
    group = GroupConstants.DEBUGGER_MODES_GROUP
)*/

@SuppressWarnings("unused")
public class RobotLocalizerDebugger extends OpModeBase {
    private RobotLocalizer localizer;

    public RobotLocalizerDebugger() { super(Team.RED, false, true); }

    @Override
    public void runOpMode() {
        initialize();

        localizer = new RobotLocalizer(robotPosition);

        waitForStart();

        runStart();

        while (opModeIsActive()) {
            robotPosition.updatePose(turret.getRealAngle());

            TelemetryHandler.addData("Pose", robotPosition.getPose().toString());
            TelemetryHandler.addData("Localizer Pose", localizer.getPose().toString());
            TelemetryHandler.addData("Localizer Velocity", localizer.getVelocity().toString());
            TelemetryHandler.addData("Pose Velocity", robotPosition.getPoseVelocity().toString());
            TelemetryHandler.update();
        }

        runStop();
    }
}
