//package org.firstinspires.ftc.teamcode.Teleop.Subsystems;
//
//import com.qualcomm.robotcore.hardware.DcMotor;
//import com.qualcomm.robotcore.hardware.DcMotorEx;
//import com.qualcomm.robotcore.hardware.DcMotorSimple;
//import com.qualcomm.robotcore.hardware.HardwareMap;
//import com.qualcomm.robotcore.util.Range;
//
//import org.firstinspires.ftc.teamcode.Vision.AutonLimeLight;
//import org.firstinspires.ftc.teamcode.Vision.LimeLightTracking;
//
//public class LLTRACKINGAutoOrientate {
//
//    private DcMotorEx frontLeftMotor, frontRightMotor, backLeftMotor, backRightMotor;
//
//    private AutonLimeLight autonLimeLight;
//    private LimeLightTracking llTracking;
//
//    public double targetError;
//    public double error;
//    public double goalX = 0;
//    public double theta;
//    public boolean targetSeen;
//
//    public static final double kP = 0.015;
//    public static final double minPower = 0.12;
//    public static final double maxPower = 0.6;
//    public static final double tolerance = 1.5;
//
//    public double bluePos1X = 91.59;
//    public double bluePos2X = 87.84;
//    public double bluePos3X = 80.69;
//    public double bluePos4X = 76.68;
//    public double bluePos1Y = 49.72;
//    public double bluePos5x = 91.9;
//    public double bluePos6x = 87.7;
//    public double bluePos7x = 81.48;
//    public double bluePos8x = 77.12;
//    public double bluePos2Y = 87.14;
//
//    public double redPos1X = 50.93;
//    public double redPos2X = 55.19;
//    public double redPos3X = 60.98;
//    public double redPos4X = 65.13;
//    public double redPos1Y = 86.64;
//    public double redPos5x = 50.91;
//    public double redPos6x = 54.81;
//    public double redPos7x = 60.5;
//    public double redPos8x = 64.22;
//    public double redPos2Y = 55.32;
//
//    public LLTRACKINGAutoOrientate(HardwareMap hardwareMap) {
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
//        llTracking = new LimeLightTracking(hardwareMap);
////        autonLimeLight = new AutonLimeLight(hardwareMap);
//    }
//
////    public void TeleopUpdate() {
////        llTracking.Update();
////
////    }
//    public double MinRotateAngle(double angle) {
//        while (angle > 180) angle -= 360;
//        while (angle <= -180) angle += 360;
//        return angle;
//    }
//
//    public double ZoneBlue() {
//        llTracking.ZoneFinder(llTracking.botX(), llTracking.botY());
//
//        int column = llTracking.getColumn(llTracking.botX());
//        int row = llTracking.getRow(llTracking.botY());
//
//        double x = llTracking.botX();
//        double y = llTracking.botY();
//
//        if (column == 0 && (row == 0 || row == 1)) {
//            theta = Math.atan2(bluePos1Y - y, bluePos1X - x);
//        } else if ((column == 1 || column == 2) && (row == 0 || row == 1)) {
//            theta = Math.atan2(bluePos1Y - y, bluePos2X - x);
//        } else if (column == 3 && (row == 0 || row == 1)) {
//            theta = Math.atan2(bluePos1Y - y, bluePos3X - x);
//        } else if (column == 4 && (row == 0 || row == 1)) {
//            theta = Math.atan2(bluePos1Y - y, bluePos4X - x);
//        } else if (column == 0 && (row == 3 || row == 4)) {
//            theta = Math.atan2(bluePos2Y - y, bluePos8x - x);
//        } else if ((column == 1 || column == 2) && (row == 3 || row == 4)) {
//            theta = Math.atan2(bluePos2Y - y, bluePos7x - x);
//        } else if (column == 3 && (row == 3 || row == 4)) {
//            theta = Math.atan2(bluePos2Y - y, bluePos6x - x);
//        } else if (column == 4 && (row == 3 || row == 4)) {
//            theta = Math.atan2(bluePos2Y - y, bluePos5x - x);
//        }
//
////        return error = theta - llTracking.botHeading();
//        return MinRotateAngle(Math.toDegrees(theta) - llTracking.botHeading());
//    }
//
//    public double ZoneRed() {
//        llTracking.ZoneFinder(llTracking.botX(), llTracking.botY());
//
//        int column = llTracking.getColumn(llTracking.botX());
//        int row = llTracking.getRow(llTracking.botY());
//
//        double x = llTracking.botX();
//        double y = llTracking.botY();
//
//        if (column == 0 && (row == 0 || row == 1)) {
//            theta = Math.atan2(redPos1Y - y, redPos4X - x);
//        } else if (column == 1 && (row == 0 || row == 1)) {
//            theta = Math.atan2(redPos1Y - y, redPos3X - x);
//        } else if ((column == 2 || column == 3) && (row == 0 || row == 1)) {
//            theta = Math.atan2(redPos1Y - y, redPos2X - x);
//        } else if (column == 4 && (row == 0 || row == 1)) {
//            theta = Math.atan2(redPos1Y - y, redPos1X - x);
//        } else if (column == 0 && (row == 3 || row == 4)) {
//            theta = Math.atan2(redPos2Y - y, bluePos8x - x);
//        } else if ((column == 1 || column == 2) && (row == 3 || row == 4)) {
//            theta = Math.atan2(redPos2Y - y, bluePos7x - x);
//        } else if (column == 3 && (row == 3 || row == 4)) {
//            theta = Math.atan2(redPos2Y - y, bluePos6x - x);
//        } else if (column == 4 && (row == 3 || row == 4)) {
//            theta = Math.atan2(redPos2Y - y, bluePos5x - x);
//        }
//
////        theta = Math.toDegrees(theta);
////
////        return error = theta - llTracking.botHeading();
//        return MinRotateAngle(Math.toDegrees(theta) - llTracking.botHeading());
//    }
//    public double Error(boolean blueAlliance) {
//        if (llTracking.targetVisible) {
//            error = -llTracking.tx;
//            targetSeen = true;
//        } else {
//            error = blueAlliance ? ZoneBlue() : ZoneRed();
//            targetSeen = false;
//        }
//
//        return error;
//    }
//    public boolean Rotate(boolean blueAlliance) {
//        llTracking.OdomUpdate();
////        autonLimeLight.Update();
//        llTracking.ZoneFinder(llTracking.botX(), llTracking.botY());
//
//        if (blueAlliance) {
//            llTracking.BlueHives();
//        } else {
//            llTracking.RedHives();
//        }
//
//        error = Error(blueAlliance);
//
//        if (!Double.isFinite(error)) {
//            stopMotors();
//            return false;
//        }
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
//
//}
