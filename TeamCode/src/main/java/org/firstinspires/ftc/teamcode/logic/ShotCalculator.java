package org.firstinspires.ftc.teamcode.logic;

import org.firstinspires.ftc.teamcode.config.FieldConfig;
import org.firstinspires.ftc.teamcode.config.ShooterConfig;
import org.firstinspires.ftc.teamcode.logic.field.Goal;
import org.firstinspires.ftc.teamcode.logic.field.PlayingField;
import org.firstinspires.ftc.teamcode.logic.position.RobotPosition;
import org.firstinspires.ftc.teamcode.utils.TelemetryHandler;
import org.firstinspires.ftc.teamcode.utils.geometry.Angle;
import org.firstinspires.ftc.teamcode.utils.geometry.Distance;
import org.firstinspires.ftc.teamcode.utils.geometry.Pose2D;
import org.firstinspires.ftc.teamcode.utils.geometry.Position2D;
import org.firstinspires.ftc.teamcode.utils.geometry.Vector2D;
import org.firstinspires.ftc.teamcode.utils.geometry.Velocity2D;

/// Calculates the shot vector for a SOTM (shoot on the move) algorithm. Based on the following
/// paper: docs/moving-shot/moving-shot.pdf

public class ShotCalculator {
    private final RobotPosition robotPosition;

    private final Team team;

    private Vector2D computedShotVector;
    private Angle computedHoodAngle;

    boolean usingMovingShot = true;

    public ShotCalculator(RobotPosition robotPosition, Team team) {
        this.robotPosition = robotPosition;
        this.team = team;
    }

    /** Updates the shot vector based on the robot's current velocity and pose. */
    public void update() {
        if (usingMovingShot)
            computeMovingShotVector();
        else
            computeStationaryShotVector();

        TelemetryHandler.addData("Computed shot vector", computedShotVector.toString());
        TelemetryHandler.addData("Computed hood angle", computedHoodAngle.toString());
    }

    /** Gets the computed shot vector. Should be called after update(). */
    public Vector2D getShotVector() { return computedShotVector; }

    /**
     * Gets the magnitude of the computed shot vector. Should be called after
     * update().
     */
    public Distance getShotMagnitude() { return computedShotVector.magnitude(); }

    /**
     * Gets the angle of the computed shot vector. Should be called after
     * update().
     */
    public Angle getShotAngle() { return computedShotVector.direction(); }

    /** Gets the target hood angle for the computed shot. Should be called after update(). */
    public Angle getHoodAngle() { return computedHoodAngle; }

    /**
     * Toggles between using the moving shot calculation and the stationary shot
     * calculation.
     */
    public void toggleUsingMovingShot() { usingMovingShot = !usingMovingShot; }

    private void computeMovingShotVector() {
        TelemetryHandler.addLine("Using moving shot calculation");

        final double g = 9.81; // gravitational acceleration in m/s^2

        Vector2D shooterLinearVelocity = shooterVelocity().getLinearVelocity();
        Angle velocityAngle = shooterLinearVelocity.direction();
        Angle correctionAngle = velocityAngle.negate();
        shooterLinearVelocity = shooterLinearVelocity.rotate(correctionAngle);

        Angle theta = FieldConfig.GOAL_NORMAL_ANGLE;
        // TODO: this depends on hood angle, is it negligible?
        Distance shooterTopHeight = ShooterConfig.SHOOTER_TOP_HEIGHT;
        Distance goalHeight = FieldConfig.GOAL_ENTRY_HEIGHT;
        // TODO: this depends on turret angle, is it negligible?
        Position2D shooterPos = shooterPos().rotateAroundOrigin(correctionAngle);
        Position2D goalPos = targetGoalPos().rotateAroundOrigin(correctionAngle);

        Angle phi = shooterPos.angleTo(goalPos);
        Vector2D dHorizontal = shooterPos.subtract(goalPos);
        double dx = dHorizontal.magnitude().toMeters();
        double dy = goalHeight.subtract(shooterTopHeight).toMeters();

        double ballSpeed = dx * Math.sqrt(g / (2 * (dx * theta.tan() + dy)));
        double robotSpeed = shooterLinearVelocity.magnitude().toMeters();

        double shootSpeed = Math.sqrt(
            ballSpeed * ballSpeed - 2 * robotSpeed * ballSpeed * phi.cos() + robotSpeed * robotSpeed
        );
        // TODO: bug -> this does not give the correct virtual shooting distance
        double shootDistance = shootSpeed * dx / ballSpeed;
        double shootAngle = Math.atan2(ballSpeed * phi.sin(), ballSpeed * phi.cos() - robotSpeed);

        Distance norm = Distance.fromMeters(shootDistance);
        Angle argument = Angle.fromRadians(shootAngle);
        computedShotVector = new Vector2D(norm, argument).rotate(velocityAngle);

        // TODO: bug -> this calculates in the field's frame of reference, should be robot's
        computedHoodAngle = Angle.fromRadians(Math.atan(theta.tan() + 2 * dy / dx));
    }

    private void computeStationaryShotVector() {
        TelemetryHandler.addLine("Using stationary shot calculation");
        computedShotVector = targetGoalPos().subtract(shooterPos());
        computedHoodAngle = ShooterConfig.HOOD_DEFAULT_ANGLE;
    }

    private Position2D shooterPos() {
        Pose2D robotPose = robotPosition.getPose();
        return robotPose.addRelative(ShooterConfig.SHOOTER_RELATIVE_POSITION);
    }

    private Velocity2D shooterVelocity() {
        return robotPosition.getPointVelocity(ShooterConfig.SHOOTER_RELATIVE_POSITION);
    }

    public Position2D targetGoalPos() {
        // Target goal depends on the side of the field the robot is in
        Goal.AbsolutePlace targetSide = shooterPos().getY().leq(FieldConfig.FIELD_SIZE.halve())
            ? Goal.AbsolutePlace.AUDIENCE
            : Goal.AbsolutePlace.OPPOSITE;
        Goal targetGoal = new Goal(team, targetSide);
        return PlayingField.goalPose(targetGoal).getPosition();
    }
}
