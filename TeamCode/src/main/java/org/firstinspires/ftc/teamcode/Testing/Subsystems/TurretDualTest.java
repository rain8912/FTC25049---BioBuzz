//package org.firstinspires.ftc.teamcode.Testing.Subsystems;
//
//import com.qualcomm.robotcore.hardware.DcMotor;
//import com.qualcomm.robotcore.hardware.DcMotorEx;
//import com.qualcomm.robotcore.hardware.HardwareMap;
//import com.qualcomm.robotcore.util.ElapsedTime;
//import com.qualcomm.robotcore.util.Range;
//
//import org.firstinspires.ftc.teamcode.Vision.AutonLimeLight;
////import org.firstinspires.ftc.teamcode.Vision.LimeLightTracking;
//
////gear ratio
////calculate for ticks per degree:
////  Ticks per degree = (Encoder CPR x Total Gear Reduction) / 360
////
//// Dt = elapsed time (reset timer)
//// if tag !valid: break, motor = 0, last error = 0;
//// if tag valid:
//
////error = goal - tx
////Pterm = error x Kp
////check Dt > 0
////if false Dterm = 0
////if true Dterm = ((error - last error) / Dt) * Kd
//
////if absolute error < tolerance, motor = 0
////if true: power = clip (Pterm +  dTerm), -0.4 to 0.4
//// motor = power
//// last error = error
//public class TurretDualTest {
//
//    private DcMotorEx motor;
////    private LimeLightTracking llTracking;
//    private AutonLimeLight autonLimeLight;
//
//    public double teleopAngleOffset, autonAngleOffset, autonPTerm, teleopPTerm;
//
//    public double kP = 0.0;
//    public double kD = 0.0;
//    public double goalX = 0;
//    public double lastError, error;
//    public double angleTolerance = 0.2;
//    public final double maxPower = 0.6;
//    public double autonPower, teleopPower;
//
//    public ElapsedTime elapsedTime = new ElapsedTime();
//
//    public TurretDualTest(HardwareMap hardwareMap) {
//        motor = hardwareMap.get(DcMotorEx.class, "turretMotor");
//
//        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
//
////        llTracking = new LimeLightTracking(hardwareMap);
//        autonLimeLight = new AutonLimeLight(hardwareMap);
//    }
//
//    public void Update() {
//        autonLimeLight.Update();
////        llTracking.Update();
//    }
//
//    public void setKp(double newKp) {
//        kP = newKp;
//    }
//
//    public double getKp() {
//        return kP;
//    }
//
//    public void setKd(double newKd) {
//        kD = newKd;
//    }
//
//    public double getKd() {
//        return kD;
//    }
//
//    public void resetTimer() {
//        elapsedTime.reset();
//    }
//
////    public void Update() {
////        autonLimeLight.Update();
////        llTracking.Update();
////
////        double dT = elapsedTime.seconds();
////
////        if (!autonLimeLight.ResultValid() || !llTracking.ResultValid()) {
////            motor.setPower(0);
////            lastError = 0;
////            return;
////        }
////
////        double autonError = goalX - autonLimeLight.tx;
////        double teleopError = goalX - llTracking.tx;
////
////        double autonPTerm = autonError * kP;
////        double teleopPTerm = teleopError * kP;
////
////        double dTerm = 0;
////
////        if (dT > 0) {
////            dTerm = ((error - lastError) / dT) * kD;
////        }
////
////        if (Math.abs(error) < angleTolerance) {
////            autonPower = 0;
////            teleopPower = 0;
////        } else {
////            autonPower = Range.clip(autonPTerm + dTerm, -maxPower, maxPower);
////            teleopPower = Range.clip(teleopPTerm + dTerm, -maxPower, maxPower);
////        }
////    }
//
//    public void AutonHeadingOffset() {
//
//        double dT = elapsedTime.seconds();
//
//        if (!autonLimeLight.ResultValid()) {
//            motor.setPower(0);
//            lastError = 0;
//        }
//
//        if (autonLimeLight.targetVisible) {
//            autonAngleOffset = goalX - autonLimeLight.tx;
//            autonPTerm = autonAngleOffset * kP;
//        }
//
//        if (dT > 0) {
//            autonPower = 0;
//        } else {
//            autonPower = Range.clip(autonAngleOffset + autonPTerm, -maxPower, maxPower);
//        }
//
//        motor.setPower(autonPower);
//        lastError = autonAngleOffset;
//    }
//
//    public void TeleopHeadingOffset() {
//
//        double dT = elapsedTime.seconds();
//
//        if (!llTracking.ResultValid()) {
//            motor.setPower(0);
//            lastError = 0;
//        }
//
//        if (autonLimeLight.targetVisible) {
//            teleopAngleOffset = goalX - llTracking.tx;
//            teleopPTerm = teleopAngleOffset * kP;
//        }
//
//        if (dT > 0) {
//            teleopPower = 0;
//        } else {
//            teleopPower = Range.clip(teleopAngleOffset + teleopPTerm, -maxPower, maxPower);
//        }
//
//        motor.setPower(teleopPower);
//        lastError = teleopAngleOffset;
//    }
//}
