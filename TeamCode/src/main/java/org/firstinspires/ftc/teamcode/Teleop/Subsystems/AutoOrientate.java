package org.firstinspires.ftc.teamcode.Teleop.Subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.Auton.AutonAutoOrientate;
import org.firstinspires.ftc.teamcode.Vision.OdometryHiveTracking;
import org.firstinspires.ftc.teamcode.Vision.SimpleLimeLight;
import org.firstinspires.ftc.teamcode.Vision.LimeLightTracking;

public class AutoOrientate {

    private DcMotorEx frontLeftMotor, frontRightMotor, backLeftMotor, backRightMotor;

    private SimpleLimeLight simpleLimeLight;
    private LimeLightTracking llTracking;
    private OdometryHiveTracking odomTracking;

    public double targetError;
    public double goalX = 0;

    public static final double kP = 0.015;
    public static final double minPower = 0.12;
    public static final double maxPower = 0.6;
    public static final double tolerance = 1.5;

    public AutoOrientate(HardwareMap hardwareMap, LimeLightTracking llTracking, SimpleLimeLight simpleLimeLight) {
        frontLeftMotor = hardwareMap.get(DcMotorEx.class, "frontLeftMotor");
        frontRightMotor = hardwareMap.get(DcMotorEx.class,"frontRightMotor");
        backLeftMotor = hardwareMap.get(DcMotorEx.class, "backLeftMotor");
        backRightMotor = hardwareMap.get(DcMotorEx.class, "backRightMotor");

        frontLeftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeftMotor.setDirection(DcMotorSimple.Direction.REVERSE);

        frontLeftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        this.llTracking = llTracking;
        this.simpleLimeLight = simpleLimeLight;

//        odomTracking = new OdometryHiveTracking(hardwareMap);
    }

    //    public void TeleopUpdate() {
//        llTracking.Update();
//
//    }
    public double MinRotateAngle(double angle) {
        while (angle > 180) angle -= 360;
        while (angle <= -180) angle += 360;
        return angle;
    }

    public boolean SimpleRotate(boolean blueAlliance) {

        if (!simpleLimeLight.targetVisible) {
            stopMotors();
            return false;
        }

        double error = -simpleLimeLight.tx;

        if (Math.abs(error) <= tolerance) {
            stopMotors();
            return true;
        }

        double turnPower = error * kP;

        if (turnPower > 0) {
            turnPower = Range.clip(turnPower + minPower, minPower, maxPower);
        } else {
            turnPower = Range.clip(turnPower - minPower, -maxPower, -minPower);
        }

        frontRightMotor.setPower(turnPower);
        frontLeftMotor.setPower(-turnPower);
        backRightMotor.setPower(turnPower);
        backLeftMotor.setPower(-turnPower);

        return false;
    }

    public boolean GridRotate(boolean blueAlliance) {

        if (!llTracking.targetVisible) {
            stopMotors();
            return false;
        }

        double error = -llTracking.tx;

        if (Math.abs(error) <= tolerance) {
            stopMotors();
            return true;
        }

        double turnPower = error * kP;

        if (turnPower > 0) {
            turnPower = Range.clip(turnPower + minPower, minPower, maxPower);
        } else {
            turnPower = Range.clip(turnPower - minPower, -maxPower, -minPower);
        }

        frontRightMotor.setPower(turnPower);
        frontLeftMotor.setPower(-turnPower);
        backRightMotor.setPower(turnPower);
        backLeftMotor.setPower(-turnPower);

        return false;
    }

//    public boolean OdomRotate(boolean blueAlliance) {
//        odomTracking.odomUpdate();
//        odomTracking.BotX();
//        odomTracking.BotY();
//
//        double goalX = odomTracking.GoalX(blueAlliance);
//        double goalY = odomTracking.GoalY(blueAlliance);
//
//        double targetHeading = odomTracking.Displacement();
//        double currentHeading = odomTracking.BotHeading();

//        double error = MinRotateAngle(targetHeading - currentHeading);

//        if (Math.abs(error) <= tolerance) {
//            stopMotors();
//            return true;
//        }

//        double turnPower = error * kP;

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

    public void stopMotors() {
        frontLeftMotor.setPower(0);
        frontRightMotor.setPower(0);
        backLeftMotor.setPower(0);
        backRightMotor.setPower(0);
    }

    public boolean SimpleTeleopAligned() {
        return simpleLimeLight.targetVisible && Math.abs(simpleLimeLight.tx) <= AutonAutoOrientate.tolerance;
    }
    public boolean GridTeleopAligned() {
        return llTracking.targetVisible && Math.abs(llTracking.tx) <= AutonAutoOrientate.tolerance;
    }
}