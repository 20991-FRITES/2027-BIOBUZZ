package org.firstinspires.ftc.teamcode.opmodes;

import com.pedropathing.follower.Follower;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.ElapsedTime;
import java.util.List;
import org.firstinspires.ftc.teamcode.config.HardwareConfig;
import org.firstinspires.ftc.teamcode.hardware.servo.AxonMini;
import org.firstinspires.ftc.teamcode.hardware.servo.GBStandardServo;
import org.firstinspires.ftc.teamcode.logic.Movement;
import org.firstinspires.ftc.teamcode.logic.ShotCalculator;
import org.firstinspires.ftc.teamcode.logic.ShotHandler;
import org.firstinspires.ftc.teamcode.logic.Team;
import org.firstinspires.ftc.teamcode.logic.field.PlayingField;
import org.firstinspires.ftc.teamcode.logic.position.OdometryHandler;
import org.firstinspires.ftc.teamcode.logic.position.RobotPosition;
import org.firstinspires.ftc.teamcode.modules.actuator.Intake;
import org.firstinspires.ftc.teamcode.modules.actuator.Shooter;
import org.firstinspires.ftc.teamcode.modules.actuator.Transfer;
import org.firstinspires.ftc.teamcode.modules.actuator.Turret;
import org.firstinspires.ftc.teamcode.modules.sensor.GamepadController;
import org.firstinspires.ftc.teamcode.pedropathing.Constants;
import org.firstinspires.ftc.teamcode.utils.TelemetryHandler;
import org.firstinspires.ftc.teamcode.utils.mock.AnalogAxonInputMock;
import org.firstinspires.ftc.teamcode.utils.mock.AxonMiniMock;

public abstract class OpModeBase extends LinearOpMode {
    protected ElapsedTime runtime;

    protected List<LynxModule> hubs;

    protected final Team team;
    protected final boolean useFarStartPose;
    protected final boolean shouldResetPose;

    protected RobotPosition robotPosition;
    protected Follower follower;
    protected ShotCalculator shotCalculator;

    protected Movement move;

    protected Shooter shooter;
    protected ShotHandler shotHandler;

    protected Intake intake;

    protected GamepadController gamepadController;
    protected Turret turret;
    protected OdometryHandler odometryHandler;

    public OpModeBase(Team team, boolean useFarStartPose, boolean shouldResetPose) {
        this.team = team;
        this.useFarStartPose = useFarStartPose;
        this.shouldResetPose = shouldResetPose;
    }

    @Override public abstract void runOpMode();

    protected void initialize() {
        TelemetryHandler.instantiate(telemetry);

        // For better performance, update only once per frame
        hubs = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : hubs) {
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
        }

        runtime = new ElapsedTime();

        odometryHandler = new OdometryHandler(hardwareMap, PlayingField.startPose(team), gamepad1);

        robotPosition = RobotPosition.getInstance(
            hardwareMap, team, useFarStartPose, shouldResetPose, odometryHandler
        );
        follower = Constants.createFollower(hardwareMap, robotPosition);
        shotCalculator = new ShotCalculator(robotPosition, team);

        gamepadController = new GamepadController(runtime, gamepad1);

        DcMotorEx moveFL = hardwareMap.get(DcMotorEx.class, HardwareConfig.FRONT_LEFT_MOTOR_ID);
        DcMotorEx moveFR = hardwareMap.get(DcMotorEx.class, HardwareConfig.FRONT_RIGHT_MOTOR_ID);
        DcMotorEx moveBL = hardwareMap.get(DcMotorEx.class, HardwareConfig.BACK_LEFT_MOTOR_ID);
        DcMotorEx moveBR = hardwareMap.get(DcMotorEx.class, HardwareConfig.BACK_RIGHT_MOTOR_ID);
        move = new Movement(
            robotPosition,
            shotCalculator,
            team,
            moveFL,
            moveFR,
            moveBL,
            moveBR,
            Movement.MovementMode.FIELD_CENTRIC
        );

        DcMotorEx intakeMotor1 = hardwareMap.get(DcMotorEx.class, HardwareConfig.INTAKE_MOTOR_1_ID);
        DcMotorEx intakeMotor2 = hardwareMap.get(DcMotorEx.class, HardwareConfig.INTAKE_MOTOR_2_ID);
        intake = new Intake(intakeMotor1, intakeMotor2);

        DcMotorEx transferMotor =
            hardwareMap.get(DcMotorEx.class, HardwareConfig.TRANSFER_MOTOR_ID);
        Transfer transfer = new Transfer(transferMotor);
        this.shotHandler = new ShotHandler(transfer);

        DcMotorEx shooterMotor = hardwareMap.get(DcMotorEx.class, HardwareConfig.SHOOTER_MOTOR_ID);
        GBStandardServo hoodServo =
            hardwareMap.get(GBStandardServo.class, HardwareConfig.SHOOTER_HOOD_SERVO_ID);
        shooter = new Shooter(shooterMotor, hoodServo);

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

    protected void runStart() {
        runtime.reset();
        robotPosition.start();
    }

    protected void runStop() { robotPosition.stop(); }

    protected void update() {
        TelemetryHandler.update();

        for (LynxModule hub : hubs) {
            hub.clearBulkCache();
        }

        gamepadController.update();

        robotPosition.updatePose(turret.getRealAngle());

        shotCalculator.update();
        shooter.update(shotCalculator.getShotMagnitude(), shotCalculator.getHoodAngle());
        turret.setTargetAngle(shotCalculator.getShotAngle().subtract(robotPosition.getHeading()));

        turret.setTargetAngle(
            shotCalculator.getShotAngle().subtract(robotPosition.getPose().getHeading())
        );
        turret.apply();

        TelemetryHandler.addData("Shooting target distance", shotCalculator.getShotMagnitude());
        TelemetryHandler.addData("Shooting target angle", shotCalculator.getShotAngle());
        TelemetryHandler.addData("Hood target angle", shotCalculator.getHoodAngle());
    }

    protected void log() {
        TelemetryHandler.addData("Team", team);
        TelemetryHandler.addData("Runtime", runtime.seconds());

        // Log state
        System.out.println("------- Robot State Log -------");
        System.out.println("Shooter State: " + shooter.getCurrentState().toString());
        System.out.println("Transfer State: " + shotHandler.getCurrentState().toString());
        System.out.println("Intake State: " + intake.getCurrentState().toString());
        System.out.println("Move State: " + move.getCurrentState().toString());
        System.out.println("Robot Position: " + robotPosition.getPose().toString());
        System.out.println("-----------------------------------");
    }

    protected void apply(boolean usingFollower) {
        if (usingFollower)
            follower.update();
        else
            move.apply();

        intake.apply();
        shotHandler.apply();
        shooter.apply();
        turret.apply();
    }

    protected void apply() { apply(false); }
}
