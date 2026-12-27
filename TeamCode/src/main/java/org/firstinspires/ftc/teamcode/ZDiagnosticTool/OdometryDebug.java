package org.firstinspires.ftc.teamcode.ZDiagnosticTool;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.UnnormalizedAngleUnit;
import org.firstinspires.ftc.teamcode.Sensor.OdometryWheels;
import org.firstinspires.ftc.teamcode.Vision.OdometryHiveTracking;

@TeleOp(name = "Odometry Debug", group = "Diagnostics")
public class OdometryDebug extends OpMode {
    private static final double DRIVE_POWER = 0.30;
    private static final double STICK_DEADBAND = 0.05;

    private DcMotorEx frontLeft, frontRight, backLeft, backRight;
    private OdometryWheels odometry;
    private final OdometryHiveTracking aim = new OdometryHiveTracking();
    private GoBildaPinpointDriver pinpoint;
    private boolean previousA;
    private double xOffset, yOffset;

    @Override
    public void init() {
        frontLeft = driveMotor("frontLeftMotor", DcMotorSimple.Direction.REVERSE);
        frontRight = driveMotor("frontRightMotor", DcMotorSimple.Direction.FORWARD);
        backLeft = driveMotor("backLeftMotor", DcMotorSimple.Direction.REVERSE);
        backRight = driveMotor("backRightMotor", DcMotorSimple.Direction.FORWARD);

        // Use main TeleOp's pod settings and perform its single startup IMU calibration.
        odometry = new OdometryWheels(hardwareMap);
        // This is the same hardware device; use this handle to read diagnostics only.
        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        xOffset = pinpoint.getXOffset(DistanceUnit.INCH);
        yOffset = pinpoint.getYOffset(DistanceUnit.INCH);
        telemetry.setMsTransmissionInterval(100);
    }

    @Override
    public void init_loop() {
        odometry.Update();
        telemetry.addLine("Keep robot still during IMU calibration; wait for READY.");
        showReadings();
    }

    @Override
    public void start() {
        previousA = gamepad1.a;
    }

    @Override
    public void loop() {
        odometry.Update();

        double forward = stick(-gamepad1.left_stick_y);
        double strafe = stick(gamepad1.left_stick_x) * 1.1;
        double turn = stick(gamepad1.right_stick_x);
        boolean zeroPressed = gamepad1.a && !previousA;
        previousA = gamepad1.a;

        if (zeroPressed) {
            stopDrive();
            if (forward == 0.0 && strafe == 0.0 && turn == 0.0
                    && pinpoint.getDeviceStatus() == GoBildaPinpointDriver.DeviceStatus.READY) {
                // Set the pose origin only. Raw ticks and IMU calibration are preserved.
                odometry.setPos(0.0, 0.0, 0.0);
                odometry.Update();
                telemetry.addLine("Pose zeroed. Raw encoder counts are unchanged.");
            } else {
                telemetry.addLine("To zero: stop the robot, release sticks, wait for READY, then press A again.");
            }
        } else if (pinpoint.getDeviceStatus() == GoBildaPinpointDriver.DeviceStatus.READY) {
            double denominator = Math.max(1.0, Math.abs(forward) + Math.abs(strafe) + Math.abs(turn));
            frontLeft.setPower(DRIVE_POWER * (forward + strafe + turn) / denominator);
            frontRight.setPower(DRIVE_POWER * (forward - strafe - turn) / denominator);
            backLeft.setPower(DRIVE_POWER * (forward - strafe + turn) / denominator);
            backRight.setPower(DRIVE_POWER * (forward + strafe - turn) / denominator);
        } else {
            stopDrive();
            telemetry.addLine("Drive paused: Pinpoint is not READY.");
        }

        showReadings();
    }

    private DcMotorEx driveMotor(String name, DcMotorSimple.Direction direction) {
        DcMotorEx motor = hardwareMap.get(DcMotorEx.class, name);
        motor.setPower(0.0);
        motor.setDirection(direction);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        return motor;
    }

    private double stick(double value) {
        return Math.abs(value) > STICK_DEADBAND ? value : 0.0;
    }

    private void showReadings() {
        telemetry.addLine("Left stick: drive/strafe | Right stick X: turn | Power cap: 30%");
        telemetry.addLine("A: zero X/Y/heading while stationary (does not reset raw ticks)");
        telemetry.addLine("At heading 0: forward +X, strafe right -Y. Forward pod: X port; strafe pod: Y port.");
        telemetry.addData("Pinpoint status", pinpoint.getDeviceStatus());
        // Only the pivot coordinates are used here. They are identical for both alliances.
        aim.update(odometry.botX(), odometry.botY(), odometry.heading(), false);
        telemetry.addData("Chassis X, Y (in)", "%.3f, %.3f", odometry.botX(), odometry.botY());
        telemetry.addData("Pivot X, Y (in)", "%.3f, %.3f", aim.pivotX, aim.pivotY);
        telemetry.addData("Center travel from zero (in)", "%.3f", Math.hypot(odometry.botX(), odometry.botY()));
        telemetry.addData("Heading (deg, wrapped)", "%.2f", odometry.heading());
        telemetry.addData("Heading (deg, continuous)", "%.2f", pinpoint.getHeading(UnnormalizedAngleUnit.DEGREES));
        telemetry.addData("Raw X pod (forward ticks)", pinpoint.getEncoderX());
        telemetry.addData("Raw Y pod (strafe ticks)", pinpoint.getEncoderY());
        telemetry.addData("X pod offset (in)", "%.3f", xOffset);
        telemetry.addData("Y pod offset (in)", "%.3f", yOffset);
        telemetry.update();
    }

    private void stopDrive() {
        frontLeft.setPower(0.0);
        frontRight.setPower(0.0);
        backLeft.setPower(0.0);
        backRight.setPower(0.0);
    }

    @Override
    public void stop() {
        stopDrive();
    }
}
