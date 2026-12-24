package org.firstinspires.ftc.teamcode.Vision;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Sensor.OdometryWheels;

import java.util.List;

public class SimpleLimeLight {

    private Limelight3A limelight;

    public double tx;
    public double x, y, heading;
    public boolean targetVisible;

    public double lastSeenTx;
    public boolean targetSeen;

    private double lastTimeStamp = Double.NaN;
    private final ElapsedTime revTimer = new ElapsedTime();

    public SimpleLimeLight(HardwareMap hardwareMap) {
        limelight = hardwareMap.get(Limelight3A.class,"limelight");

        limelight.setPollRateHz(100);
        limelight.pipelineSwitch(0);
        limelight.start();

        revTimer.reset();
    }

    public void Update(boolean blueAlliance, double botY) {

        int[] selectedTags;

        if (blueAlliance) {
            selectedTags = BlueTagSelector(botY);
        } else {
            selectedTags = RedTagSelector(botY);
        }

        UpdateTarget(selectedTags[0], selectedTags[1]);
    }

    public int[] RedTagSelector(double botY) {
        if (botY >= 72) {
            return new int[]{32, 31};
        } else if (botY <= 72) {
            return new int[]{36, 35};
        }

        return new int[] {32, 31};
    }
    public int[] BlueTagSelector(double botY) {
        if (botY >= 72) {
            return new int[] {44, 43};
        } else if (botY <= 72) {
            return new int[] {39, 40};
        }

        return new int[] {39, 40};
    }

    public void UpdateTarget(int selectedID1, int selectedID2) {

        tx = Double.NaN;
        targetVisible = false;

        LLResult llResult = limelight.getLatestResult();

        if (llResult != null && llResult.isValid()) {
            List<LLResultTypes.FiducialResult> detection = llResult.getFiducialResults();
            for (LLResultTypes.FiducialResult april : detection) {
                if (april.getFiducialId() == selectedID1 || april.getFiducialId() == selectedID2) {

                    double timeStamp = llResult.getTimestamp();

                    if (timeStamp != lastTimeStamp) {
                        lastTimeStamp = timeStamp;
                        revTimer.reset();
                    }

                    if (revTimer.milliseconds() > 100) {
                        targetSeen = false;
                        return;
                    }

                    targetVisible = true;
                    tx = april.getTargetXDegrees();

                    lastSeenTx = tx;
                    targetSeen = true;

                    return;
                }
            }
        }

        if (revTimer.milliseconds() > 100) {
            targetSeen = false;
        }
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