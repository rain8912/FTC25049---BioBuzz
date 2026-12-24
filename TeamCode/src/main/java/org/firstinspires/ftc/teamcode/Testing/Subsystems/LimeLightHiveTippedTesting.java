//package org.firstinspires.ftc.teamcode.Testing.Subsystems;

//import com.qualcomm.hardware.limelightvision.LLResult;
//import com.qualcomm.hardware.limelightvision.LLResultTypes;
//import com.qualcomm.hardware.limelightvision.Limelight3A;
//import com.qualcomm.robotcore.hardware.HardwareMap;

//import java.util.List;

//public class LimeLightHiveTippedTesting {

//    public Limelight3A limelight;

//    public int counter;

//    public boolean targetVisible;
//    public double tx;

//    public LimeLightHiveTippedTesting(HardwareMap hardwareMap) {
//        limelight = hardwareMap.get(Limelight3A.class, "limelight");

//        limelight.setPollRateHz(100);
//        limelight.pipelineSwitch(0);
//        limelight.start();
//    }

//    public void UpdateTarget() {
//        tx = Double.NaN;
//        targetVisible = false;

//        LLResult llResult = limelight.getLatestResult();

//        if (llResult != null && llResult.isValid()) {
//            List<LLResultTypes.FiducialResult> detection = llResult.getFiducialResults();
//            for (LLResultTypes.FiducialResult april : detection) {
//                if (april.getFiducialId() == 39) {
//                    targetVisible = true;
//                    tx = april.getTargetXDegrees();
//                }
//            }
//        }
//    }

//    public int HiveTimer() {
//        if (targetVisible) {
//            counter = 0;
//        } else {
//            counter ++;
//        }
//        return counter;
//    }

//    public boolean HiveTipped() {
//        if (targetVisible) {
//            return false;
//        } else if (counter >= 20) {
//            return true;
//        }
//        return false;
//    }
//}
