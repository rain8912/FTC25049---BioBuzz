//package org.firstinspires.ftc.teamcode.Testing.Subsystems;

//import com.acmerobotics.dashboard.config.Config;
//import com.arcrobotics.ftclib.controller.PIDController;
//import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
//import com.qualcomm.robotcore.hardware.DcMotor;
//import com.qualcomm.robotcore.hardware.DcMotorEx;
//import com.qualcomm.robotcore.hardware.DcMotorSimple;
//import com.qualcomm.robotcore.hardware.HardwareMap;
//import com.qualcomm.robotcore.util.Range;

//import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

//import java.util.Map;
//import java.util.TreeMap;

//BANG BANG PID

//@Config
//public class ShooterTesting {

//    private final DcMotorEx motor;
//    private final PIDController velocityController;
//    private GoBildaPinpointDriver pinpoint;
//    public static double TICKS_PER_REV = 28.0;

//    private boolean shooterRunning;

//    public double currentVelo;
//    public double rpmThreshold;
//    public double rpmError;
//    public double commandedPower;
//    public String pidfStatus = "OFF";

//    private long sustainedErrorStartNanos;
//    private double goalX = cord;


//    public static class PIDFshooterConfig {
//        public double kP = 0.00018;
//        public double kI = 0.00002;
//        public double kD = 0.000001;
//        public double kF = 0.00016;
//        public double kS = 0.087;
//        public double targetVelo = 3750.0;
//        public double minimumTargetError = 200;
//        public double integralPowerLimit = 0.10;
//    }

//    public static PIDFshooterConfig sConfig = new PIDFshooterConfig();

//    public ShooterTesting(HardwareMap hardwareMap) {
//        motor = hardwareMap.get(DcMotorEx.class, "shooterMotor");
//        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
//        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
//        motor.setDirection(DcMotorSimple.Direction.REVERSE);

//        velocityController = new PIDController(sConfig.kP, sConfig.kI, sConfig.kD);
//        rpmThreshold = sConfig.targetVelo - sConfig.minimumTargetError;

//        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class,"pinpoint");

//        pinpoint.setOffsets(-2.080380315, -5.340875984, DistanceUnit.MM);
//        pinpoint.setEncoderDirections(
//                GoBildaPinpointDriver.EncoderDirection.FORWARD,
//                GoBildaPinpointDriver.EncoderDirection.FORWARD
//        );
//        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
//    }


//    /**
//     * Enables closed-loop speed control. Call update() once every OpMode loop.
//     */
//    public void startShooter() {
//        shooterRunning = true;
//        velocityController.reset();
//        velocityController.setSetPoint(sConfig.targetVelo);
//    }

//    /**
//     * Disables closed-loop speed control and stops the shooter motor.
//     */
//    public void stopShooter() {
//        shooterRunning = false;
//        velocityController.reset();
//        motor.setPower(0.0);
//    }

//    /**
//     * Compatibility alias for existing OpModes.
//     */
//    public void startShoot() {
//        startShooter();
//    }

//    /**
//     * Compatibility alias for existing OpModes.
//     */
//    public void stopShoot() {
//        stopShooter();
//    }

//    public boolean isShooterRunning() {
//        return shooterRunning;
//    }

//    public int getRawPosition() {
//        return motor.getCurrentPosition();
//    }

//    public double getRPM() {
//        return (motor.getVelocity() * 60.0) / TICKS_PER_REV;
//    }

//    /**
//     * Runs one FTCLib PIDF update. Call this repeatedly while the shooter is running.
//     */
//    public void update() {
//        currentVelo = getRPM();
//        rpmThreshold = sConfig.targetVelo - sConfig.minimumTargetError;

//        if (!shooterRunning || sConfig.targetVelo <= 0.0) {
//            velocityController.reset();
//            rpmError = sConfig.targetVelo - currentVelo;
//            commandedPower = 0.0;
//            pidfStatus = shooterRunning ? "SET TARGET RPM" : "OFF";
//            sustainedErrorStartNanos = 0L;
//            motor.setPower(0.0);
//            return;
//        }

//        double integralLimit = Math.abs(sConfig.integralPowerLimit);
//        if (sConfig.kI == 0.0) {
//            velocityController.clearTotalError();
//            velocityController.setIntegrationBounds(0.0, 0.0);
//        } else {
//            double maxIntegralError = integralLimit / Math.abs(sConfig.kI);
//            velocityController.setIntegrationBounds(-maxIntegralError, maxIntegralError);
//        }

//        velocityController.setPID(sConfig.kP, sConfig.kI, sConfig.kD);
//        velocityController.setSetPoint(sConfig.targetVelo);

//        rpmError = sConfig.targetVelo - currentVelo;
//        double pidPower = velocityController.calculate(currentVelo);
//        double feedforwardPower = sConfig.kF * sConfig.targetVelo
//                + sConfig.kS * Math.signum(sConfig.targetVelo);

//        commandedPower = Range.clip(pidPower + feedforwardPower, 0.0, 1.0);
//        motor.setPower(commandedPower);
//        updatePidfStatus();
//    }

//    private void updatePidfStatus() {
//        if (Math.abs(rpmError) <= 100.0) {
//            pidfStatus = "ON TARGET";
//            sustainedErrorStartNanos = 0L;
//            return;
//        }

//        long now = System.nanoTime();
//        if (sustainedErrorStartNanos == 0L) {
//            sustainedErrorStartNanos = now;
//            pidfStatus = "RECOVERING";
//            return;
//        }

//        if (now - sustainedErrorStartNanos < 1_200_000_000L) {
//            pidfStatus = "RECOVERING";
//        } else if (rpmError > 0.0 && commandedPower >= 0.98) {
//            pidfStatus = "POWER LIMITED";
//        } else if (rpmError > 0.0) {
//            pidfStatus = "TUNE: SUSTAINED UNDERSPEED";
//        } else {
//            pidfStatus = "TUNE: SUSTAINED OVERSPEED";
//        }
//    }

//    public static final TreeMap<Double,Double> rpmLUT = new TreeMap<>(
//            Map.ofEntries(
//                    Map.entry(83.9807,1655.0),
//                    Map.entry(74.0116,1669.5),
//                    Map.entry(63.4386, 1618.3),
//                    Map.entry(58.5297, 1596.9),
//                    Map.entry(41.8645,1535.0)
//            )
//    );

//    public static double rpmComp(double dist) {

//        if (dist <= rpmLUT.firstKey()) return rpmLUT.firstEntry().getValue();
//        if (dist >= rpmLUT.lastKey())  return rpmLUT.lastEntry().getValue();

//        Map.Entry<Double, Double> lower = rpmLUT.floorEntry(dist);
//        Map.Entry<Double, Double> upper = rpmLUT.ceilingEntry(dist);

//        if (lower == null || upper == null) {
//            return rpmLUT.lastEntry().getValue();
//        }

//        if (lower.getKey().equals(upper.getKey())) {
//            return lower.getValue();
//        }

//        double x0 = lower.getKey();
//        double y0 = lower.getValue();
//        double x1 = upper.getKey();
//        double y1 = upper.getValue();

//        double t = (dist - x0) / (x1 - x0);
//        double newtarget = y0 + t * (y1 - y0);
//        return newtarget;
//    }

//    public static double Distance(double botX, double botY, double goalX, double goalY) {
//        double dx = botX - goalX;
//        double dy = botY - goalY;
//        double distance = Math.hypot(dx, dy);
//        return distance;
//    }
//}
