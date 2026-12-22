package org.firstinspires.ftc.teamcode.opmodes.debug;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.teamcode.config.HardwareConfig;
import org.firstinspires.ftc.teamcode.modules.actuator.Turret;
import org.firstinspires.ftc.teamcode.modules.sensor.GamepadController;
import org.firstinspires.ftc.teamcode.opmodes.GroupConstants;
import org.firstinspires.ftc.teamcode.utils.TelemetryHandler;
import org.firstinspires.ftc.teamcode.utils.TimeHelpers;
import org.firstinspires.ftc.teamcode.utils.geometry.Angle;
import org.firstinspires.ftc.teamcode.utils.mock.AnalogAxonInputMock;
import org.firstinspires.ftc.teamcode.utils.mock.AxonMiniMock;
import org.firstinspires.ftc.teamcode.utils.servo.AxonMini;

@TeleOp(
    name = GroupConstants.TEST_MODES_GROUP + ": Turret OpMode",
    group = GroupConstants.TEST_MODES_GROUP
)
@Config
@SuppressWarnings("unused")
public class TurretOpMode extends LinearOpMode {
    public static double REVOLUTIONS_PER_SECOND = 1.0;

    private Turret turret;

    private ElapsedTime runtime;
    private GamepadController gamepadController;

    private Angle turretAngle = Angle.fromDegrees(0);

    @Override
    public void runOpMode() {
        initialize();

        waitForStart();

        double prevTime = TimeHelpers.getRuntime();
        while (opModeIsActive()) {
            double newTime = TimeHelpers.getRuntime();
            runStep(newTime - prevTime);
            prevTime = newTime;
        }
    }

    private void initialize() {
        TelemetryHandler.instantiate(telemetry);

        runtime = new ElapsedTime();
        gamepadController = new GamepadController(runtime, gamepad1);

        AxonMini turret1 = hardwareMap.get(AxonMini.class, HardwareConfig.TURRET_SERVO_1_ID);
        AxonMini turret2 = hardwareMap.get(AxonMini.class, HardwareConfig.TURRET_SERVO_2_ID);

        AnalogInput turretEncoder1 =
            hardwareMap.get(AnalogInput.class, HardwareConfig.TURRET_SERVO_1_ENCODER_ID);
        AnalogInput turretEncoder2 =
            hardwareMap.get(AnalogInput.class, HardwareConfig.TURRET_SERVO_2_ENCODER_ID);

        if (turretEncoder1 instanceof AnalogAxonInputMock && turret1 instanceof AxonMiniMock) {
            ((AxonMiniMock) turret1).associateMockEncoder((AnalogAxonInputMock) turretEncoder1);
            ((AxonMiniMock) turret2).associateMockEncoder((AnalogAxonInputMock) turretEncoder2);
        }

        turret = new Turret(turret1, turret2, turretEncoder1, turretEncoder2);
    }


    private void drawTurret(
            TelemetryPacket packet,
            double actualAngle,
            double targetAngle
    ) {
        var overlay = packet.fieldOverlay();

        double radius = 20;
        double turretRadius = 14;
        double indicatorLength = 18;
        double tickInnerRadius = 21;
        double tickOuterRadius = 24;
        double labelRadius = 29;

        // Normalize angles to [0, 360)
        actualAngle = ((actualAngle % 360) + 360) % 360;
        targetAngle = ((targetAngle % 360) + 360) % 360;

        // Shortest signed angular error [-180, 180)
        double error = ((targetAngle - actualAngle + 540) % 360) - 180;

        // =========================
        // Turret housing
        // =========================

        overlay
                .setFill("#333333")
                .setStroke("white")
                .setStrokeWidth(1)
                .fillCircle(0, 0, radius)
                .strokeCircle(0, 0, radius);

        // Inner rotating turret
        overlay
                .setFill("#555555")
                .setStroke("#AAAAAA")
                .setStrokeWidth(1)
                .fillCircle(0, 0, turretRadius)
                .strokeCircle(0, 0, turretRadius);

        // =========================
        // Reference axes
        // =========================

        overlay
                .setStroke("#777777")
                .setStrokeWidth(1)
                .strokeLine(0, -labelRadius, 0, labelRadius)
                .strokeLine(-labelRadius, 0, labelRadius, 0);

        // =========================
        // Degree graduations
        // =========================

        for (int angle = 0; angle < 360; angle += 30) {
            double rad = Math.toRadians(angle);

            double inner = tickInnerRadius;
            double outer = tickOuterRadius;

            // Longer ticks every 90 degrees
            if (angle % 90 == 0) {
                outer += 2;
            }

            double x1 = inner * Math.sin(rad);
            double y1 = inner * Math.cos(rad);

            double x2 = outer * Math.sin(rad);
            double y2 = outer * Math.cos(rad);

            overlay
                    .setStroke("#AAAAAA")
                    .setStrokeWidth((int) (angle % 90 == 0 ? 1.5 : 0.75))
                    .strokeLine(x1, y1, x2, y2);

            // Labels
            double labelX = labelRadius * Math.sin(rad);
            double labelY = labelRadius * Math.cos(rad);

            String label = angle + "°";

            overlay
                    .setFill("white")
                    .fillText(
                            label,
                            labelX - 5,
                            labelY + 3,
                            "9px Arial",
                            0,
                            false
                    );
        }

        // =========================
        // Actual orientation
        // =========================

        double actualRad = Math.toRadians(actualAngle);

        double actualX = indicatorLength * Math.sin(actualRad);
        double actualY = indicatorLength * Math.cos(actualRad);

        overlay
                .setStroke("#00FF00")
                .setStrokeWidth(3)
                .strokeLine(0, 0, actualX, actualY);

        // Actual endpoint
        overlay
                .setFill("#00FF00")
                .fillCircle(actualX, actualY, 1.5);

        // =========================
        // Target orientation
        // =========================

        double targetRad = Math.toRadians(targetAngle);

        double targetX = indicatorLength * Math.sin(targetRad);
        double targetY = indicatorLength * Math.cos(targetRad);

        overlay
                .setStroke("#FF3333")
                .setStrokeWidth(3)
                .strokeLine(0, 0, targetX, targetY);

        // Target endpoint
        overlay
                .setFill("#FF3333")
                .fillCircle(targetX, targetY, 1.5);

        // =========================
        // Center pivot
        // =========================

        overlay
                .setFill("white")
                .fillCircle(0, 0, 2);

        // =========================
        // Numerical information
        // =========================

        overlay
                .setFill("#00FF00")
                .fillText(
                        String.format("ACT: %.1f°", actualAngle),
                        -radius,
                        -radius - 12,
                        "10px Arial",
                        0,
                        false
                );

        overlay
                .setFill("#FF3333")
                .fillText(
                        String.format("TGT: %.1f°", targetAngle),
                        -radius,
                        radius + 24,
                        "10px Arial",
                        0,
                        false
                );

        overlay
                .setFill("#FFFF00")
                .fillText(
                        String.format("ERR: %.1f°", error),
                        -radius,
                        radius + 36,
                        "10px Arial",
                        0,
                        false
                );
    }


    private void runStep(double deltaTime) {
        gamepadController.update();

        double delta = gamepadController.gamepad.left_stick_x * REVOLUTIONS_PER_SECOND * deltaTime;
        turretAngle = turretAngle.add(Angle.fromDegrees(delta * 360));
        TelemetryHandler.addData("Turret physical target angle", turretAngle);

        turret.setTargetAngle(turretAngle);
        turret.apply();

        TelemetryPacket packet = new TelemetryPacket(false);

        drawTurret(
                packet,
                turret.getRealAngle().toDegrees(),
                turretAngle.toDegrees()
        );

        FtcDashboard.getInstance().sendTelemetryPacket(packet);

        TelemetryHandler.update();
    }
}
