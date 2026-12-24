//package org.firstinspires.ftc.teamcode.Vision;
//
//import com.qualcomm.hardware.limelightvision.LLResult;
//import com.qualcomm.hardware.limelightvision.LLResultTypes;
//import com.qualcomm.hardware.limelightvision.Limelight3A;
//import com.qualcomm.robotcore.hardware.HardwareMap;
//
//import org.firstinspires.ftc.teamcode.Sensor.OdometryWheels;
//
//import java.util.List;
//
//public class AutonLimeLight {
//
//    public Limelight3A limelight;
//    public OdometryWheels pinpoint;
//
//    public int[] redTags = {35, 32};
//    public int[] blueTags = {43, 40};
//    public int redID, blueID;
//
//    public double tx, ty, ta;
//    public boolean tyRange, taRange = false;
//    public boolean targetVisible = false;
//
////    public double firstStoredTx, firstStoredTy, firstStoredTa, secondStoredTx, secondStoredTy, secondStoredTa;
////    public boolean firstDetection = true;
////    public boolean secondDetection = false;
//
//    public int safetyTimer = 0;
//
//    public AutonLimeLight(HardwareMap hardwareMap) {
//        limelight = hardwareMap.get(Limelight3A.class, "limelight");
//        pinpoint = new OdometryWheels(hardwareMap);
//
//        limelight.setPollRateHz(100);
//        limelight.pipelineSwitch(0);
//        limelight.start();
//    }
//
//    public void update() {
//        pinpoint.Update();
//    }
//
//    public double botY() {
//        return pinpoint.GetYPos();
//    }
//    public double botX() {
//        return pinpoint.GetXPos();
//    }
//    public double botHeading() {
//        return pinpoint.heading();
//    }
//
//    public int BlueIDSelector() {
//        if (botX() >= 69.919619685) {
//            blueID = 43;
//        } else if (botX() <= 69.919619685) {
//            blueID = 40;
//        }
//        return blueID;
//    }
//
//    public int RedIDSelector() {
//        if (botX() >= 69.919619685) {
//            redID = 32;
//        } else if (botX() <= 69.919619685) {
//            redID = 35;
//        }
//        return redID;
//    }
//
//    public void BlueAuton() {
//        blueID = BlueIDSelector();
//        UpdateTarget(blueID);
//    }
//
//    public void RedAuton() {
//        redID = RedIDSelector();
//        UpdateTarget(redID);
//    }
//
//    public void UpdateTarget(int selectedID) {
//        tx = Double.NaN;
//        targetVisible = false;
//
//        LLResult llResult = limelight.getLatestResult();
//
//        if (llResult != null && llResult.isValid()) {
//            List<LLResultTypes.FiducialResult> detection = llResult.getFiducialResults();
//            for (LLResultTypes.FiducialResult april : detection) {
//                if (april.getFiducialId() == selectedID) {
//                    targetVisible = true;
//                    tx = april.getTargetXDegrees();
//                    ty = april.getTargetYDegrees();
//                    ta = april.getTargetArea();
//
////                    firstStoredTy = april.getTargetYDegrees();
////                    firstStoredTa = april.getTargetArea();
////
////                    firstDetection = false;
////                    secondDetection = true;
//
//                    return;
//
////                } else if (april.getFiducialId() == selectedID && secondDetection) {
////                    targetVisible = true;
////                    tx = april.getTargetXDegrees();
////
////                    secondStoredTx = april.getTargetXDegrees();
////                    secondStoredTy = april.getTargetYDegrees();
////                    secondStoredTa = april.getTargetArea();
////
////                    secondDetection = false;
////                    firstDetection = true;
////
////                    return;
//                }
//            }
//        }
//    }
//
//    public int HiveTimer() {
//        if (targetVisible) {
//            safetyTimer = 0;
//        } else {
//            safetyTimer ++;
//        }
//        return safetyTimer;
//    }
//
//    public boolean HiveTipped() {
//        if (targetVisible) {
//            return false;
//        } else if (safetyTimer >= 20) {
//            return true;
//        }
//        return false;
//    }
////    boolean inRange = (firstStoredTy >= ty -1) && (firstStoredTy <= ty + 1);
////    public boolean HiveTip() {
////        if (firstStoredTy >= ((ty + 0.5)  (ty - 0.5)) )
////    }
//    public boolean ResultValid() {
//        LLResult llResult = limelight.getLatestResult();
//
//        if (llResult != null && llResult.isValid()) {
//            return true;
//        } else {
//            return false;
//        }
//    }
//}
