//package org.firstinspires.ftc.teamcode.Testing.Subsystems;

//import com.qualcomm.robotcore.hardware.DcMotor;
//import com.qualcomm.robotcore.hardware.DcMotorEx;
//import com.qualcomm.robotcore.hardware.HardwareMap;
//import com.qualcomm.robotcore.util.Range;

//import org.firstinspires.ftc.teamcode.Vision.AutonLimeLight;
//import org.firstinspires.ftc.teamcode.Vision.LimeLightTracking;
//import org.firstinspires.ftc.teamcode.Vision.SimpleLimeLight;

//import com.acmerobotics.dashboard.config.Config;

//@Config
//public class TurretTesting {

//    public DcMotorEx turretMotor;

//    public LimeLightTracking gridLimeLight;
//    public SimpleLimeLight simpleLimeLight;
//    public AutonLimeLight autoLimeLight;

//    public double currentAngle, targetAngle, error, motorPower, turretDegrees;

//    public static class PIDConfig {
//        public double kP = 0.015;
//        public double kI = 0.0;
//        public double kD = 0.0;
//        public double minPower = 0.3;
//        public double maxPower = 1.0;
//        public double tolerance = 2.0;
//    }

//    public static PIDConfig config = new PIDConfig();

//    public int encoderTicks;
//    public TurretTesting(HardwareMap hardwareMap) {
//        turretMotor = hardwareMap.get(DcMotorEx.class, "turretMotor");
//        turretMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//        turretMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
//        turretMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

//        gridLimeLight = new LimeLightTracking(hardwareMap);
//        simpleLimeLight = new SimpleLimeLight(hardwareMap);
//        autoLimeLight = new AutonLimeLight(hardwareMap);
//    }

//    public void Update() {
//        currentAngle = TicksToDegrees();
//    }

//    public void SetTargetAngle(double angle) {
//        targetAngle = Range.clip(angle, -600, 600);
//    }

//    public void Power() {
//        Error();

//        if (!Double.isFinite(error) || Math.abs(error) <= config.tolerance) {
//            motorPower = 0.0;
//            return;
//        }

//        double limit = Range.clip(config.maxPower, 0.0, 1.0);
//        double minimum = Range.clip(config.minPower, 0.0, limit);
//        double magnitude = Range.clip(config.kP * Math.abs(error), minimum, limit);
//        motorPower = Math.copySign(magnitude, error);
//    }

//    public void Rotate() {
//        Update();
//        Power();

//        turretMotor.setPower(motorPower);
//    }

//    public void UpdateTargeting(double tx, boolean targetVisible) {

//        if (!targetVisible) {
//            return;
//        }

//        targetAngle = Range.clip(currentAngle - tx, -600, 600);
//    }
//    public double TurretTicks() {
//        return turretMotor.getCurrentPosition();
//    }
//    public double TicksToDegrees() {
//        encoderTicks = turretMotor.getCurrentPosition();

//        turretDegrees = (encoderTicks/819.0) * 360;

//        return turretDegrees;
//    }
//    public double Error() {
//        return error = targetAngle - currentAngle;
//    }

//    public void OdomTrack(double botX, double botY, double heading, double goalX, double goalY) {
//        double dx = goalX - botX;
//        double dy = goalY - botY;

//        double goalHeading = Math.toDegrees(Math.atan2(dy, dx));

//        double turretTarget = goalHeading - heading;

//        while (turretTarget > 180) {
//            turretTarget -= 360;
//        }

//        while (turretTarget < -180) {
//            turretTarget += 360;
//        }

//        SetTargetAngle(turretTarget);
//    }
//    public void Stop() {
//        motorPower = 0.0;
//        turretMotor.setPower(0.0);
//    }
//}
