package org.firstinspires.ftc.teamcode.opmodes.debug;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.AnalogInput;
import org.firstinspires.ftc.teamcode.hardware.servo.AxonMini;
import org.firstinspires.ftc.teamcode.opmodes.GroupConstants;
import org.firstinspires.ftc.teamcode.utils.TelemetryHandler;

@SuppressWarnings("unused")
@TeleOp(
    name = GroupConstants.TEST_MODES_GROUP + ": Axon OpMode",
    group = GroupConstants.TEST_MODES_GROUP
)
@Config
public class AxonTest extends LinearOpMode {
    public static String AXON_ID = "axon";
    public static String AXON_ENCODER_ID = "encoder";
    public static double AXON_POS = 0.0;

    private AxonMini axon;
    private AnalogInput encoder;

    @Override
    public void runOpMode() {
        initialize();

        waitForStart();

        while (opModeIsActive()) {
            runStep();
        }
    }

    private void initialize() {
        TelemetryHandler.instantiate(telemetry);

        axon = hardwareMap.get(AxonMini.class, AXON_ID);
        encoder = hardwareMap.get(AnalogInput.class, AXON_ENCODER_ID);
    }

    private void runStep() {
        axon.setPosition(AXON_POS);
        TelemetryHandler.addData("Target pos", AXON_POS);
        TelemetryHandler.addData("Encoder voltage", encoder.getVoltage());
        TelemetryHandler.addData("Encoder max voltage", encoder.getMaxVoltage());
        TelemetryHandler.addData("Ratio", encoder.getVoltage() / encoder.getMaxVoltage());
        TelemetryHandler.addData("*x350", encoder.getVoltage() / encoder.getMaxVoltage() * 350);
        TelemetryHandler.addData("*x360", encoder.getVoltage() / encoder.getMaxVoltage() * 360);
        TelemetryHandler.update();
    }
}
