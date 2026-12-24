//package org.firstinspires.ftc.teamcode.Auton;
//
//import com.qualcomm.robotcore.hardware.DcMotor;
//import com.qualcomm.robotcore.hardware.DcMotorEx;
//import com.qualcomm.robotcore.hardware.DcMotorSimple;
//import com.qualcomm.robotcore.hardware.HardwareMap;
//import com.qualcomm.robotcore.util.Range;
//
//import org.firstinspires.ftc.teamcode.Vision.AutonLimeLight;
//import org.firstinspires.ftc.teamcode.Vision.LimeLightTracking;
//import org.firstinspires.ftc.teamcode.Vision.SimpleLimeLight;
//
//public class AutonAutoOrientate {
//
//    private DcMotorEx frontLeftMotor, frontRightMotor, backLeftMotor, backRightMotor;
//
//    private AutonLimeLight limeLight;
//
//    public double targetError;
//    public double goalX = 0;
//
//    public static final double kP = 0.015;
//    public static final double minPower = 0.12;
//    public static final double maxPower = 0.6;
//    public static final double tolerance = 1.5;
//
//    public AutonAutoOrientate(HardwareMap hardwareMap) {
//        frontLeftMotor = hardwareMap.get(DcMotorEx.class, "frontLeftMotor");
//        frontRightMotor = hardwareMap.get(DcMotorEx.class,"frontRightMotor");
//        backLeftMotor = hardwareMap.get(DcMotorEx.class, "backLeftMotor");
//        backRightMotor = hardwareMap.get(DcMotorEx.class, "backRightMotor");
//
//        frontLeftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
//        backLeftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
//
//        frontLeftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//        frontRightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//        backLeftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//        backRightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//
////        llTracking = new LimeLightTracking(hardwareMap);
//        limeLight = new AutonLimeLight(hardwareMap);
//    }
//
//    //    public void TeleopUpdate() {
////        llTracking.Update();
////
////    }
//    public double MinRotateAngle(double angle) {
//        while (angle > 180) angle -= 360;
//        while (angle <= -180) angle += 360;
//        return angle;
//    }
//
//    public boolean Rotate(boolean blueAlliance) {
////        llTracking.OdomUpdate();
//        limeLight.update();
//
//        if (blueAlliance) {
//            limeLight.BlueAuton();
//        } else {
//            limeLight.RedAuton();
//        }
//
//        if (!limeLight.targetVisible) {
//            stopMotors();
//            return false;
//        }
//
//        double error = -limeLight.tx;
//
//        if (Math.abs(error) <= tolerance) {
//            stopMotors();
//            return true;
//        }
//
//        double turnPower = error * kP;
//
//        if (turnPower > 0) {
//            turnPower = Range.clip(turnPower + minPower, minPower, maxPower);
//        } else {
//            turnPower = Range.clip(turnPower - minPower, -maxPower, -minPower);
//        }
//
//        frontRightMotor.setPower(turnPower);
//        frontLeftMotor.setPower(-turnPower);
//        backRightMotor.setPower(turnPower);
//        backLeftMotor.setPower(-turnPower);
//
//        return false;
//    }
//
//    public void stopMotors() {
//        frontLeftMotor.setPower(0);
//        frontRightMotor.setPower(0);
//        backLeftMotor.setPower(0);
//        backRightMotor.setPower(0);
//    }
//
//    public boolean AutonAligned() {
//        return limeLight.targetVisible && Math.abs(limeLight.tx) <= AutonAutoOrientate.tolerance;
//    }
//}