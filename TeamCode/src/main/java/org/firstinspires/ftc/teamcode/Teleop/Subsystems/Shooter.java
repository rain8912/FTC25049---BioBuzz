package org.firstinspires.ftc.teamcode.Teleop.Subsystems;

import com.acmerobotics.dashboard.config.Config;
import com.arcrobotics.ftclib.controller.PIDController;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.Range;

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
public class Shooter {
    private final DcMotorEx motor;
    private final PIDController velocityController;
    private final VoltageSensor voltageSensor;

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
        public double minimumTargetError = 200;
        public double integralPowerLimit = 0.10;
    }

    public static PIDFshooterConfig sConfig = new PIDFshooterConfig();

    public Shooter(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotorEx.class, "shooterMotor");
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        voltageSensor = hardwareMap.voltageSensor.iterator().next();

        velocityController = new PIDController(sConfig.kP, sConfig.kI, sConfig.kD);
        rpmThreshold = sConfig.targetVelo - sConfig.minimumTargetError;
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

        double voltage = voltageSensor.getVoltage();
        if (!Double.isFinite(voltage) || voltage <= 0.0) {
            voltage = 12.5;
        }

        velocityController.setPID(sConfig.kP, sConfig.kI, sConfig.kD);
        velocityController.setSetPoint(activeTargetVelo);
        rpmError = activeTargetVelo - currentVelo;

        double pidPower = velocityController.calculate(currentVelo);
        double feedforwardPower =
                sConfig.kF * activeTargetVelo + sConfig.kS;

        // kF/kS were tuned near 12.5 V; scale output to compensate for battery voltage.
        double voltageScale = 12.5 / voltage;
        commandedPower = Range.clip(
                (pidPower + feedforwardPower) * voltageScale,
                0.0, 1.0
        );

        motor.setPower(commandedPower);
    }

    public void setDistanceTarget(double botX, double botY, double goalX, double goalY, boolean isShooting) {
        double dist = Distance(botX, botY, goalX, goalY);
        sConfig.targetVelo = rpmComp(dist);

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
