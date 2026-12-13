package opmodes.marceau;

import com.acmerobotics.dashboard.config.Config;
import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import opmodes.GroupConstants;
import utils.TelemetryHandler;

@Config
@Configurable
@TeleOp(name = "Marceau's TeleOp", group = GroupConstants.MARCEAU_GROUP)
public class SimpleTeleOp extends OpMode {
    public static double SPEED_COEFF = 1;
    private DcMotorEx fl;
    private DcMotorEx fr;
    private DcMotorEx bl;
    private DcMotorEx br;

    @Override
    public void init() {
        TelemetryHandler.addLine("- Hello, I am SimpleTeleOp");
        fl = hardwareMap.get(DcMotorEx.class, "fl");
        fr = hardwareMap.get(DcMotorEx.class, "fr");
        bl = hardwareMap.get(DcMotorEx.class, "bl");
        br = hardwareMap.get(DcMotorEx.class, "br");
    }

    @Override
    public void loop() {
        double forward = -gamepad1.left_stick_y;
        double strafe = gamepad1.left_stick_x;
        double turn = gamepad1.right_stick_x;
        fl.setPower(forward - strafe - turn);
        fr.setPower(forward + strafe + turn);
        bl.setPower(forward + strafe - turn);
        br.setPower(forward - strafe + turn);

        double denominator = Math.max(Math.abs(forward) + Math.abs(strafe) + Math.abs(turn), 1.0);

        fl.setPower(((forward - strafe - turn) / denominator) * SPEED_COEFF);
        fr.setPower(((forward + strafe + turn) / denominator) * SPEED_COEFF);
        bl.setPower(((forward + strafe - turn) / denominator) * SPEED_COEFF);
        br.setPower(((forward - strafe + turn) / denominator) * SPEED_COEFF);

        TelemetryHandler.addData(" ->Forward:", forward);
        TelemetryHandler.addData(" ->Strafe:", strafe);
        TelemetryHandler.addData(" ->Turn:", turn);
        TelemetryHandler.addData("  ->Front Left :", fl.getPower());
        TelemetryHandler.addData("  ->Front Right :", fr.getPower());
        TelemetryHandler.addData("  ->Back Left :", bl.getPower());
        TelemetryHandler.addData("  ->Back Right :", br.getPower());
    }
}
