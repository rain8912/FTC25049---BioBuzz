package org.firstinspires.ftc.teamcode.Testing.Subsystems;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.arcrobotics.ftclib.controller.PIDController;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.Servo.FlowerRamp;
import org.firstinspires.ftc.teamcode.Servo.TransferGate;
import org.firstinspires.ftc.teamcode.Teleop.Subsystems.Intake;

import java.util.Map;
import java.util.TreeMap;

//BANG BANG PID
//kf: 0.00022, kp: 0.00018, ks: 0.09784, 3600;

//old:     public static class PIDFshooterConfig {
//        public double kP = 0.00018;
//        public double kI = 0.00002;
//        public double kD = 0.000001;
//        public double kF = 0.00016;
//        public double kS = 0.087;
//        public double targetVelo = 3650;
//        public double minimumTargetError = 200;
//        public double integralPowerLimit = 0.10;
//    }

//belt: kf: 0.0001658, kp: 0.0001, ks: 0.06525

//Map.entry(distance, speed);

@Config
@TeleOp(name = "ShooterTest", group = "Testing")
public class ShooterTest extends OpMode {
    private static final double GATE_TO_INTAKE_MS = 500.0;

    private DcMotorEx motor;
    private PIDController velocityController;
    private Intake intake;
    private Servo gate;
    private FlowerRamp flowerRamp;
    private final ElapsedTime revTimer = new ElapsedTime();
    private boolean shooterOn, gateOpened, shooterIntakePending, rampDown;
    private boolean previousCircle, previousRB, previousLB, previousSquare;
    private enum IntakeCommand { STOPPED, INTAKE, OUTTAKE }
    private IntakeCommand intakeCommand = IntakeCommand.STOPPED;

    public static double TICKS_PER_REV = 28.0;

    private boolean shooterRunning;
    private double activeTargetVelo;

    public double currentVelo;
    public double rpmThreshold;
    public double rpmError;
    public double commandedPower;


    public static class PIDFshooterConfig {
        public double kP = 0.0001;
        public double kI = 0.0000;
        public double kD = 0;
        public double kF = 0.000177;
        public double kS = 0.0435;
        public double targetVelo = 3350;
        public double minimumTargetError = 50;
        public double integralPowerLimit = 0.10;
    }

    public static PIDFshooterConfig sConfig = new PIDFshooterConfig();

    @Override
    public void init() {
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        motor = hardwareMap.get(DcMotorEx.class, "shooterMotor");
        motor.setPower(0.0);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        velocityController = new PIDController(sConfig.kP, sConfig.kI, sConfig.kD);
        rpmThreshold = sConfig.targetVelo - sConfig.minimumTargetError;
        intake = new Intake(hardwareMap);
        commandIntake(IntakeCommand.STOPPED);
        // Match TransferGate without calling Servo.close(), which closes the device.
        gate = hardwareMap.get(Servo.class, "gate");
        gate.setDirection(Servo.Direction.REVERSE);
        closeGate();
        flowerRamp = new FlowerRamp(hardwareMap);
        telemetry.addLine("Tune ShooterTest > sConfig in Dashboard. START spins the wheel in standby.");
        telemetry.addLine("Circle: shoot | RB: intake | LB: reverse | Square: ramp + intake");
        telemetry.addLine("Aim manually. Auto feed starts 500 ms after the gate opens at the RPM threshold.");
        telemetry.update();
    }

    @Override
    public void start() {
        previousCircle = gamepad1.circle;
        previousRB = gamepad1.right_bumper;
        previousLB = gamepad1.left_bumper;
        previousSquare = gamepad1.square;
        shooterOn = gateOpened = shooterIntakePending = rampDown = false;
        closeGate();
        commandIntake(IntakeCommand.STOPPED);
        flowerRamp.OpenPos();
        standbyShooter();
    }

    @Override
    public void loop() {
        // Read Dashboard changes every loop without resetting the PID controller.
        activeTargetVelo = Math.max(0.0, sConfig.targetVelo);
        shooterRunning = activeTargetVelo > 0.0;
        update();
        updateShotControls();
        updateIntakeControls();

        telemetry.addData("targetRPM", activeTargetVelo);
        telemetry.addData("actualRPM", currentVelo);
        telemetry.addData("rpmError", rpmError);
        telemetry.addData("motorPower", commandedPower);
        telemetry.addData("Shot requested", shooterOn);
        telemetry.addData("Gate open", gateOpened);
        telemetry.addData("Auto feed pending", shooterIntakePending);
        telemetry.addData("Intake command", intakeCommand);
        telemetry.addData("Ramp down", rampDown);
        telemetry.addLine("Circle: shoot | RB: intake | LB: reverse | Square: ramp + intake");
        telemetry.update();
    }

    private void updateShotControls() {
        if (gamepad1.circle && !previousCircle) {
            shooterOn = !shooterOn;
            if (shooterOn) {
                startShooter();
                gateOpened = false;
                shooterIntakePending = true;
            } else {
                standbyShooter();
                closeGate();
                shooterIntakePending = false;
                commandIntake(IntakeCommand.STOPPED);
            }
        }
        previousCircle = gamepad1.circle;

        if (shooterOn && !gateOpened && shooterRunning && activeTargetVelo > 0.0
                && currentVelo >= rpmThreshold) {
            gate.setPosition(TransferGate.gConfig.openPos);
            revTimer.reset();
            gateOpened = true;
        }
    }

    private void updateIntakeControls() {
        boolean collect = gamepad1.right_bumper && !previousRB;
        boolean reverse = gamepad1.left_bumper && !previousLB;
        boolean ramp = gamepad1.square && !previousSquare;
        previousRB = gamepad1.right_bumper;
        previousLB = gamepad1.left_bumper;
        previousSquare = gamepad1.square;

        // As in Teleop, manual commands cancel auto feed for the rest of this shot.
        if (collect || reverse || ramp) {
            shooterIntakePending = false;
            if (ramp) {
                rampDown = !rampDown;
                if (rampDown) flowerRamp.DownPos();
                else flowerRamp.OpenPos();
                commandIntake(rampDown ? IntakeCommand.INTAKE : IntakeCommand.STOPPED);
            } else {
                IntakeCommand requested = reverse ? IntakeCommand.OUTTAKE : IntakeCommand.INTAKE;
                commandIntake(intakeCommand == requested ? IntakeCommand.STOPPED : requested);
            }
            return;
        }

        // This stationary tuner has no alignment check; aim the robot manually.
        if (shooterOn && gateOpened && shooterIntakePending
                && revTimer.milliseconds() >= GATE_TO_INTAKE_MS) {
            commandIntake(IntakeCommand.INTAKE);
            shooterIntakePending = false;
        }
    }

    private void commandIntake(IntakeCommand command) {
        intakeCommand = command;
        switch (command) {
            case INTAKE:
                intake.StartIntake();
                break;
            case OUTTAKE:
                intake.StartOuttake();
                break;
            case STOPPED:
                intake.StopIntake();
                break;
        }
    }

    private void closeGate() {
        gate.setPosition(TransferGate.gConfig.closePos);
        gateOpened = false;
    }

    @Override
    public void stop() {
        shooterOn = shooterIntakePending = false;
        if (gate != null) closeGate();
        if (intake != null) commandIntake(IntakeCommand.STOPPED);
        if (motor != null && velocityController != null) stopShooter();
    }

    public void startShooter() {
        setTargetVelocity(sConfig.targetVelo);
    }

    public void standbyShooter() {
        setTargetVelocity(Math.max(0.0, sConfig.targetVelo));
    }

    public void stopShooter() {
        setTargetVelocity(0.0);
        motor.setPower(0.0);
    }

    private void setTargetVelocity(double targetVelocity) {
        activeTargetVelo = targetVelocity;
        shooterRunning = activeTargetVelo > 0.0;
        velocityController.reset();
        if (shooterRunning) {
            velocityController.setSetPoint(activeTargetVelo);
        }
    }

    public void startShoot() {
        startShooter();
    }

    public void stopShoot() {
        stopShooter();
    }

    public boolean isShooterRunning() {
        return shooterRunning;
    }

    public double getRPM() {
        return (motor.getVelocity() * 60.0) / TICKS_PER_REV;
    }

    public void update() {
        currentVelo = getRPM();
        rpmThreshold = sConfig.targetVelo - sConfig.minimumTargetError;

        if (!shooterRunning || activeTargetVelo <= 0.0) {
            velocityController.reset();
            rpmError = -currentVelo;
            commandedPower = 0.0;
            motor.setPower(0.0);
            return;
        }

        velocityController.setPID(sConfig.kP, sConfig.kI, sConfig.kD);
        velocityController.setSetPoint(activeTargetVelo);
        rpmError = activeTargetVelo - currentVelo;

        double pidPower = velocityController.calculate(currentVelo);
        double feedforwardPower =
                sConfig.kF * activeTargetVelo + sConfig.kS;

        commandedPower = Range.clip(
                pidPower + feedforwardPower,
                0.0, 1.0
        );

        motor.setPower(commandedPower);
    }

    public void setDistanceTarget(double botX, double botY, double goalX, double goalY, boolean isShooting) {
        // Distance compensation is disabled; use the configured RPM directly.

        if (isShooting) {
            activeTargetVelo = sConfig.targetVelo;
            shooterRunning = activeTargetVelo > 0.0;
        } else {
            activeTargetVelo = Math.max(0.0, sConfig.targetVelo);
            shooterRunning = activeTargetVelo > 0.0;
        }
    }

    public boolean RPMReaches() {
        return shooterRunning && currentVelo >= sConfig.targetVelo;
    }

    public static final TreeMap<Double,Double> rpmLUT = new TreeMap<>(
            Map.ofEntries(
                    Map.entry(57.3326, 3450.0),
                    Map.entry(93.9682, 3800.0),
                    Map.entry(75.4981, 3550.0)
            )
    );

    public static double rpmComp(double dist) {

        if (dist <= rpmLUT.firstKey()) return rpmLUT.firstEntry().getValue();
        if (dist >= rpmLUT.lastKey())  return rpmLUT.lastEntry().getValue();

        Map.Entry<Double, Double> lower = rpmLUT.floorEntry(dist);
        Map.Entry<Double, Double> upper = rpmLUT.ceilingEntry(dist);

        if (lower == null || upper == null) {
            return rpmLUT.lastEntry().getValue();
        }

        if (lower.getKey().equals(upper.getKey())) {
            return lower.getValue();
        }

        double x0 = lower.getKey();
        double y0 = lower.getValue();
        double x1 = upper.getKey();
        double y1 = upper.getValue();

        double t = (dist - x0) / (x1 - x0);
        double newtarget = y0 + t * (y1 - y0);
        return newtarget;
    }

    public static double Distance(double botX, double botY, double goalX, double goalY) {
        double dx = botX - goalX;
        double dy = botY - goalY;
        double distance = Math.hypot(dx, dy);
        return distance;
    }
}
