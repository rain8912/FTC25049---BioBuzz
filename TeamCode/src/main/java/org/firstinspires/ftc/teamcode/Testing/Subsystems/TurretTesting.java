package org.firstinspires.ftc.teamcode.Testing.Subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.Vision.OdometryHiveTracking;

/**
 * Stationary aiming. All angles are degrees, positive counterclockwise.
 * The intake is chassis 0 degrees. Field 0 degrees points along +X.
 * Start with the turret physically at the marked 142.93 degree position
 * and with the cable in its reference winding before resetting the encoder.
 *
 * TeleOp calls OdomTrack once per active loop, then reads isAligned().
 * Call Stop() instead when disabled, when the pose is invalid, or on shutdown.
 */
public class TurretTesting {
    public static final double START_ANGLE = 142.93;
    public static final double TICKS_PER_REV = 816.0;

    // Retained from the original code. Verify both endpoints and the entire sweep
    // before powering the motor. These are continuous chassis angles, in degrees.
    // If the measured limits are travel FROM HOME, add START_ANGLE to each one.
    public static final double MIN_ANGLE = START_ANGLE - 540.0;
    public static final double MAX_ANGLE = START_ANGLE + 540.0;

    public final DcMotorEx turretMotor;
    public int encoderTicks;
    public double currentAngle, turretDegrees, motorPower;
    public double targetAngle = Double.NaN;
    public double error = Double.NaN;

    // Useful for telemetry. The field bearing is independent of robot heading.
    public double hiveFieldAngle = Double.NaN;
    public double hiveAngleFromRobotFront = Double.NaN;

    public static class PIDConfig {
        public double kP = 0.020;
        public double kI = 0.0;
        public double kD = 0.0;
        public double minPower = 0.7;
        public double maxPower = 0.9;
        public double tolerance = 2.0;
    }

    public static PIDConfig config = new PIDConfig();

    public TurretTesting(HardwareMap hardwareMap) {
        turretMotor = hardwareMap.get(DcMotorEx.class, "turretMotor");

        turretMotor.setPower(0);

        turretMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        turretMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        turretMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        Update(); // At 0 ticks, currentAngle is already 142.93 degrees.
    }

    public double TurretTicks() {
        return turretMotor.getCurrentPosition();
    }

    public double TicksToDegrees() {
        encoderTicks = turretMotor.getCurrentPosition();
        turretDegrees = START_ANGLE + encoderTicks * 360.0 / TICKS_PER_REV;
        return turretDegrees;
    }

    public void Update() {
        currentAngle = TicksToDegrees();
        error = targetAngle - currentAngle;
    }

    public void OdomTrack(OdometryHiveTracking aim) {
        Update();
        if (!aim.isValid()) {
            Stop();
            return;
        }
        hiveFieldAngle = aim.fieldBearing;
        hiveAngleFromRobotFront = aim.turretBearing;

        // Which turn of the turret reaches that direction with the least travel?
        SetTargetAngle(hiveAngleFromRobotFront);
        driveFromCurrentReading();
    }

    // Angles separated by 360 degrees point in the same direction.
    // Choose among reachable copies. Clipping the angle itself could miss the HIVE.
    static double nearestReachableAngle(double desired, double current,
                                         double minAngle, double maxAngle) {
        if (!Double.isFinite(desired) || !Double.isFinite(current)
                || !Double.isFinite(minAngle) || !Double.isFinite(maxAngle)
                || minAngle > maxAngle || current < minAngle || current > maxAngle) {
            return Double.NaN;
        }
        double firstTurn = Math.ceil((minAngle - desired) / 360.0);
        double lastTurn = Math.floor((maxAngle - desired) / 360.0);
        if (firstTurn > lastTurn) return Double.NaN;

        double closestTurn = Math.rint((current - desired) / 360.0);
        double allowedTurn = Math.max(firstTurn, Math.min(closestTurn, lastTurn));
        return desired + 360.0 * allowedTurn;
    }

    public void SetTargetAngle(double angle) {
        targetAngle = nearestReachableAngle(angle, currentAngle, MIN_ANGLE, MAX_ANGLE);
        error = targetAngle - currentAngle;
    }

    public void returnToStart() {
        Update();
        targetAngle = START_ANGLE;
        driveFromCurrentReading();
    }

    public double Error() {
        return error = targetAngle - currentAngle;
    }

    // This reports angular alignment only. TeleOp handles RPM, pose validity and feed timing.
    public boolean isAligned() {
        return Double.isFinite(error) && Math.abs(error) <= config.tolerance;
    }

    public void Power() {
        Error();
        if (!Double.isFinite(error) || isAligned()
                || currentAngle < MIN_ANGLE || currentAngle > MAX_ANGLE) {
            motorPower = 0.0;
            return;
        }
        double limit = Range.clip(config.maxPower, 0.0, 1.0);
        double minimum = Range.clip(config.minPower, 0.0, limit);
        double magnitude = Range.clip(config.kP * Math.abs(error), minimum, limit);
        motorPower = Math.copySign(magnitude, error);
    }

    private void driveFromCurrentReading() {
        Power();
        turretMotor.setPower(motorPower);
    }

    // For separate manual tests only. OdomTrack already commands the motor.
    public void Rotate() {
        Update();
        driveFromCurrentReading();
    }

    // Optional vision path, preserving the original tx sign convention.
    // Use separately from OdomTrack. Confirm the camera's orientation on the robot.
    public void UpdateTargeting(double tx, boolean targetVisible) {
        if (!targetVisible || !Double.isFinite(tx)) {
            Stop();
            return;
        }
        Update();
        hiveFieldAngle = Double.NaN;
        hiveAngleFromRobotFront = currentAngle - tx;
        SetTargetAngle(hiveAngleFromRobotFront);
    }

    public void Stop() {
        motorPower = 0.0;
        turretMotor.setPower(0.0);
        targetAngle = error = Double.NaN;
        hiveFieldAngle = hiveAngleFromRobotFront = Double.NaN;
    }
}
