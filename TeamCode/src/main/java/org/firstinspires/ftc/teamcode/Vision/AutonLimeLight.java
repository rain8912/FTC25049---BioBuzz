package org.firstinspires.ftc.teamcode.Vision;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Sensor.OdometryWheels;

import java.util.List;

public class AutonLimeLight {

    public Limelight3A limelight;
    public OdometryWheels pinpoint;

    public int[] redTags = {35, 32};
    public int[] blueTags = {43, 40};
    public int redID, blueID;

    public double tx, ty, ta;
    public boolean tyRange, taRange = false;
    public boolean targetVisible = false;

//    public double firstStoredTx, firstStoredTy, firstStoredTa, secondStoredTx, secondStoredTy, secondStoredTa;
//    public boolean firstDetection = true;
//    public boolean secondDetection = false;

    public int safetyTimer = 0;

    public AutonLimeLight(HardwareMap hardwareMap) {
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        pinpoint = new OdometryWheels(hardwareMap);

        limelight.setPollRateHz(100);
        limelight.pipelineSwitch(0);
        limelight.start();
    }

    public void Update(boolean blueAlliance, double botY) {
        int[] selectedTags;

        if (blueAlliance) {
            selectedTags = BlueIDSelector(botY);
        } else {
            selectedTags = RedIDSelector(botY);
        }

        UpdateTarget(selectedTags[0], selectedTags[1]);
    }
    public int[] BlueIDSelector(double botY) {
        if (botY >= 72) {
            return new int[] {44, 43};
        } else if (botY <= 72) {
            return new int[] {39, 40};
        }
        return new int[] {39, 40};
    }

    public int[] RedIDSelector(double botY) {
        if (botY >= 72) {
            return new int[] {32, 31};
        } else if (botY < 72) {
            return new int[] {36, 35};
        }
        return new int[] {32, 31};
    }

    public void UpdateTarget(int selectedID1, int selectedID2) {

        tx = Double.NaN;
        targetVisible = false;

        LLResult llResult = limelight.getLatestResult();

        if (llResult != null && llResult.isValid()) {
            List<LLResultTypes.FiducialResult> detection = llResult.getFiducialResults();
            for (LLResultTypes.FiducialResult april : detection) {
                if (april.getFiducialId() == selectedID1 || april.getFiducialId() == selectedID2) {
                    targetVisible = true;
                    tx = april.getTargetXDegrees();

//                    firstStoredTy = april.getTargetYDegrees();
//                    firstStoredTa = april.getTargetArea();
//
//                    firstDetection = false;
//                    secondDetection = true;

                    return;

//                } else if (april.getFiducialId() == selectedID && secondDetection) {
//                    targetVisible = true;
//                    tx = april.getTargetXDegrees();
//
//                    secondStoredTx = april.getTargetXDegrees();
//                    secondStoredTy = april.getTargetYDegrees();
//                    secondStoredTa = april.getTargetArea();
//
//                    secondDetection = false;
//                    firstDetection = true;
//
//                    return;
                }
            }
        }
    }

    public int HiveTimer() {
        if (targetVisible) {
            safetyTimer = 0;
        } else {
            safetyTimer ++;
        }
        return safetyTimer;
    }

    public boolean HiveTipped() {
        if (targetVisible) {
            return false;
        } else if (safetyTimer >= 20) {
            return true;
        }
        return false;
    }

    public boolean ResultValid() {
        LLResult llResult = limelight.getLatestResult();

        if (llResult != null && llResult.isValid()) {
            return true;
        } else {
            return false;
        }
    }
}
