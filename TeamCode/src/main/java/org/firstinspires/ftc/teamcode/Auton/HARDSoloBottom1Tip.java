//package org.firstinspires.ftc.teamcode.Auton;
//
//import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
//import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
//import com.qualcomm.robotcore.hardware.DcMotor;
//import com.qualcomm.robotcore.hardware.DcMotorEx;
//import com.qualcomm.robotcore.hardware.DcMotorSimple;
//import com.qualcomm.robotcore.util.ElapsedTime;
//
//import org.firstinspires.ftc.teamcode.Sensor.OdometryWheels;
//import org.firstinspires.ftc.teamcode.Servo.FlowerRamp;
//import org.firstinspires.ftc.teamcode.Servo.TransferGate;
//import org.firstinspires.ftc.teamcode.Teleop.Subsystems.Intake;
//import org.firstinspires.ftc.teamcode.Teleop.Subsystems.Shooter;
//
//@Autonomous(name = "Shoot and Park Bottom", group = "Autonomous")
//public class HARDSoloBottom1Tip extends LinearOpMode {
//
//    private static final double CLEAR_POWER = 0.3;
//    private static final long CLEAR_TIME_MS = 1000;
//    private static final double PARK_POWER = 0.25;
//    private static final long PARK_TIME_MS = 4000;
//    private static final long SHOOT_TIME_MS = 1500;
//    private static final long SPINUP_TIMEOUT_MS = 5000;
//
//    private DcMotorEx frontLeft;
//    private DcMotorEx frontRight;
//    private DcMotorEx backLeft;
//    private DcMotorEx backRight;
//    private Shooter shooter;
//    private Intake intake;
//    private TransferGate gate;
//    private OdometryWheels pinpoint;
//    private FlowerRamp flowerRamp;
//
//    @Override
//    public void runOpMode() {
//        frontLeft = hardwareMap.get(DcMotorEx.class, "frontLeftMotor");
//        frontRight = hardwareMap.get(DcMotorEx.class, "frontRightMotor");
//        backLeft = hardwareMap.get(DcMotorEx.class, "backLeftMotor");
//        backRight = hardwareMap.get(DcMotorEx.class, "backRightMotor");
//
//        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
//        backLeft.setDirection(DcMotorSimple.Direction.REVERSE);
//        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//
//        shooter = new Shooter(hardwareMap);
//        intake = new Intake(hardwareMap);
//        gate = new TransferGate(hardwareMap);
//        pinpoint = new OdometryWheels(hardwareMap);
//        flowerRamp = new FlowerRamp(hardwareMap);
//
//        gate.GateClose();
//        flowerRamp.OpenPos();
//
//        telemetry.addLine("Ready: shoot, clear forward, turn clockwise, then park");
//        telemetry.update();
//        waitForStart();
//        if (!opModeIsActive()) {
//            stopRobot();
//            return;
//        }
//
//        shooter.startShooter();
//        ElapsedTime spinupTimer = new ElapsedTime();
//        while (opModeIsActive()
//                && shooter.currentVelo < shooter.rpmThreshold
//                && spinupTimer.milliseconds() < SPINUP_TIMEOUT_MS) {
//            shooter.update();
//            telemetry.addData("Shooter RPM", shooter.currentVelo);
//            telemetry.addData("Target RPM", Shooter.sConfig.targetVelo);
//            telemetry.update();
//            idle();
//        }
//
//        if (opModeIsActive() && shooter.currentVelo >= shooter.rpmThreshold) {
//            runForMs(500);
//            if (opModeIsActive()) {
//                gate.GateOpen();
//                runForMs(500);
//                if (opModeIsActive()) {
//                    intake.ShooterIntake();
//                    runForMs(SHOOT_TIME_MS);
//                }
//            }
//        } else {
//            telemetry.addLine("Shooter did not reach speed; skipping feed");
//            telemetry.update();
//        }
//
//        gate.GateClose();
//        intake.StopIntake();
//        shooter.stopShooter();
//
//        if (opModeIsActive()) {
//            // Clear forward from the starting tile before turning.
//            setDrivePower(CLEAR_POWER);
//            runForMs(CLEAR_TIME_MS);
//            setDrivePower(0.0);
//        }
//
//        // Pinpoint is zeroed at init; -90 degrees is a 90-degree clockwise turn.
//        if (opModeIsActive() && rotateToHeading(-90.0)) {
//            setDrivePower(PARK_POWER);
//            runForMs(PARK_TIME_MS);
//        }
//        stopRobot();
//    }
//
//    private void runForMs(long durationMs) {
//        ElapsedTime timer = new ElapsedTime();
//        while (opModeIsActive() && timer.milliseconds() < durationMs) {
//            shooter.update();
//            idle();
//        }
//    }
//
//    private boolean rotateToHeading(double targetHeadingDegrees) {
//        ElapsedTime turnTimer = new ElapsedTime();
//        while (opModeIsActive() && turnTimer.milliseconds() < 4000) {
//            pinpoint.Update();
//            double heading = pinpoint.heading();
//            double error = normalizeAngle(targetHeadingDegrees - heading);
//
//            telemetry.addData("Turn heading", heading);
//            telemetry.addData("Turn error", error);
//            telemetry.update();
//
//            if (Math.abs(error) <= 2.0) {
//                setDrivePower(0.0);
//                return true;
//            }
//
//            double turnPower = Math.max(-0.35, Math.min(0.35, error * 0.012));
//            if (Math.abs(turnPower) < 0.12) {
//                turnPower = Math.copySign(0.12, error);
//            }
//
//            frontLeft.setPower(-turnPower);
//            backLeft.setPower(-turnPower);
//            frontRight.setPower(turnPower);
//            backRight.setPower(turnPower);
//            idle();
//        }
//
//        setDrivePower(0.0);
//        return false;
//    }
//
//    private double normalizeAngle(double angle) {
//        while (angle > 180.0) angle -= 360.0;
//        while (angle <= -180.0) angle += 360.0;
//        return angle;
//    }
//
//    private void setDrivePower(double power) {
//        frontLeft.setPower(power);
//        frontRight.setPower(power);
//        backLeft.setPower(power);
//        backRight.setPower(power);
//    }
//
//    private void stopRobot() {
//        setDrivePower(0.0);
//        if (intake != null) {
//            intake.StopIntake();
//        }
//        if (gate != null) {
//            gate.GateClose();
//        }
//        if (shooter != null) {
//            shooter.stopShooter();
//        }
//    }
//}
