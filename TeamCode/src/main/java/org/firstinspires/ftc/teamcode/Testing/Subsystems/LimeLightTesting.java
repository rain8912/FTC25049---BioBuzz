//package org.firstinspires.ftc.teamcode.Testing.Subsystems;

//import com.qualcomm.hardware.limelightvision.LLResult;
//import com.qualcomm.hardware.limelightvision.LLResultTypes;
//import com.qualcomm.hardware.limelightvision.Limelight3A;
//import com.qualcomm.robotcore.hardware.HardwareMap;

//import java.util.List;

//public class LimeLightTesting {
//    public Limelight3A limelight;
//    public double tx;
//    public double ty;
//    public double ta;
//    public LimeLightTesting(HardwareMap hwMap) {

//        limelight = hwMap.get(Limelight3A.class, "limelight");

//        limelight.setPollRateHz(100);
//        limelight.pipelineSwitch(1);
//        limelight.start();
//    }
//    public double aprilx() {
//        LLResult llResult = limelight.getLatestResult();

//        if (llResult != null && llResult.isValid()) {
//            List<LLResultTypes.FiducialResult> detection = llResult.getFiducialResults();
//            for (LLResultTypes.FiducialResult april : detection) {
//                if (april.getFiducialId() == 39) {
//                    tx = april.getTargetXDegrees();
//                    break;
//                }
//            }
//        }
//        return tx;
//    }

//    public double aprily() {
//        LLResult llResult = limelight.getLatestResult();

//        if (llResult != null && llResult.isValid()) {
//            List<LLResultTypes.FiducialResult> detection = llResult.getFiducialResults();
//            for (LLResultTypes.FiducialResult april : detection) {
//                if (april.getFiducialId() == 39) {
//                    ty = april.getTargetYDegrees();
//                    break;
//                }
//            }
//        }
//        return ty;
//    }

//    public double aprila() {
//        LLResult llResult = limelight.getLatestResult();

//        if (llResult != null && llResult.isValid()) {
//            List<LLResultTypes.FiducialResult> detection = llResult.getFiducialResults();
//            for (LLResultTypes.FiducialResult april : detection) {
//                if (april.getFiducialId() == 39) {
//                    ta = april.getTargetArea();
//                    break;
//                }
//            }
//        }
//        return ta;
//    }

//    public int getTagCount() {
//        LLResult llResult = limelight.getLatestResult();

//        if (llResult != null && llResult.isValid()) {
//            return llResult.getFiducialResults().size();
//        }

//        return 0;
//    }

//    public boolean detectPollen() {
//        LLResult llResult = limelight.getLatestResult();

//        if (llResult != null && llResult.isValid()) {
//            List<LLResultTypes.DetectorResult> objects = llResult.getDetectorResults();
//            for (LLResultTypes.DetectorResult object : objects) {
//                if (object.getClassName().equals("yellow_pollen")) {
//                    return true;
//                }
//            }
//        }
//        return false;
//    }

//    public double pollenDistance() {
//        LLResult llResult = limelight.getLatestResult();
//
//        if (pollen = true) {
//            List<LLResultTypes.DetectorResult> objects = llResult.getDetectorResults();
//            for (LLResultTypes.DetectorResult object : objects) {
//                if(object.getClassName().equals("yellow_pollen")) {
//                    px = object.getTargetXPixels();
//                    pa = object.getTargetXDegrees();
//                }
//            }
//        }
//        return 0;
//    }

//    public double pollenX() {
//        LLResult llResult = limelight.getLatestResult();

//        if (llResult != null && llResult.isValid()) {
//            for (LLResultTypes.DetectorResult object : llResult.getDetectorResults()) {
//                if (object.getClassName().equals("yellow_pollen")) {
//                    return object.getTargetXDegrees();
//                }
//            }
//        }
//        return 0;
//    }

//    public double pollenA() {
//        LLResult llResult = limelight.getLatestResult();

//        if (llResult != null && llResult.isValid()) {
//            for (LLResultTypes.DetectorResult object : llResult.getDetectorResults()) {
//                if (object.getClassName().equals("yellow_pollen")) {
//                    return object.getTargetArea();
//                }
//            }
//        }
//        return 0;
//    }

//    public void pipelineSwitch(int pipeline) {
//        limelight.pipelineSwitch(pipeline);
//    }
//}
