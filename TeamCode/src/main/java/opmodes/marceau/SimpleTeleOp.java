package opmodes.marceau;

import com.acmerobotics.dashboard.config.Config;
import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

import opmodes.GroupConstants;
import utils.TelemetryHandler;

@Config
@Configurable
@TeleOp(name = "Marceau's TeleOp", group = GroupConstants.MARCEAU_GROUP)
public class SimpleTeleOp extends OpMode {
    public static double SPEED_COEFF = 1;
    private DcMotor fl;
    private DcMotor fr;
    private DcMotor bl;
    private DcMotor br;
    public static double SPEED_COEFF = 1;

    @Override
    public void init() {
        TelemetryHandler.addLine("- Hello, I am SimpleTeleOp");
        fl = hardwareMap.get(DcMotor.class, "fl");
        fr = hardwareMap.get(DcMotor.class, "fr");
        bl = hardwareMap.get(DcMotor.class, "bl");
        br = hardwareMap.get(DcMotor.class, "br");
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

        double motorTurn = gamepad1.right_stick_x;
        fl.setPower(-motorTurn * SPEED_COEFF);
        fr.setPower(motorTurn * SPEED_COEFF);
        bl.setPower(-motorTurn * SPEED_COEFF);
        br.setPower(motorTurn * SPEED_COEFF);

        TelemetryHandler.addData("  ->Front Left :", fl.getPower());
        TelemetryHandler.addData("  ->Front Right :", fr.getPower());
        TelemetryHandler.addData("  ->Back Left :", bl.getPower());
        TelemetryHandler.addData("  ->Back Right :", br.getPower());
    }
}
