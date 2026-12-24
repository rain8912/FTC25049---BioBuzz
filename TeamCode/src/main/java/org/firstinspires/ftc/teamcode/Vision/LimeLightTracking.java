package org.firstinspires.ftc.teamcode.Vision;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Sensor.OdometryWheels;

import java.util.List;

public class LimeLightTracking {

    private Limelight3A limelight;

    private final int[][] blueIDS = {
            {41, 39, 39, 40, 40, 40},
            {41, 39, 39, 40, 40, 40},
            {0, 0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0, 0},
            {42, 44, 44, 43, 44, 45},
            {42, 44, 44, 43, 43, 45}
    };
    private final int[][] redIDS = {
            {35, 35, 36, 36, 36, 34},
            {35, 35, 36, 36, 36, 34},
            {0, 0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0, 0},
            {32, 31, 31, 31, 33, 33},
            {32, 32, 32, 31, 31, 33}
    };

    public double minY = 5.340875984;
    public double minX = 2.080380315;
    public double maxX = 141.919619685;
    public double maxY = 138.659124016;
    public int column, row;

    public double tx;
    public int targetID;

    public double x, y, heading;
    public boolean targetVisible;
    public double lastSeenTx;
    public boolean targetSeen;

    private double lastTimeStamp = Double.NaN;
    private final ElapsedTime revTimer = new ElapsedTime();

    public LimeLightTracking(HardwareMap hardwareMap) {
        limelight = hardwareMap.get(Limelight3A.class,"limelight");

        limelight.setPollRateHz(100);
        limelight.pipelineSwitch(0);
        limelight.start();

        revTimer.reset();
    }

    public void Update(boolean blueAlliance, double botX, double botY) {
        ZoneFinder(botX, botY);
        FindTags(blueAlliance ? blueIDS : redIDS);
    }

    public void ZoneFinder(double botX, double botY) {

        column = getColumn(botX);
        row = getRow(botY);
    }

    public int getColumn(double botX) {

        double columnSize = (maxX - minX) / 6;
        int column = (int) ((botX - minX) / columnSize);

        return Math.min(column, 5);
    }

    public int getRow(double botY) {

        double rowSize = (maxY - minY) / 6;
        int row = (int) ((botY - minY) / rowSize);

        return Math.min(row, 5);
    }

    public void BlueHives() {
        FindTags(blueIDS);
    }

    public void RedHives() {
        FindTags(redIDS);
    }

    public void FindTags(int[][] allianceTagID) {

        tx = Double.NaN;
        targetVisible = false;

        int prevID = targetID;

        if ((row < 0 || row > 5 || row == 2 || row == 3) || (column < 0 || column > 5)) {
            targetID = 0;
            targetSeen = false;
            lastSeenTx = Double.NaN;

            return;
        } else {
            targetID = allianceTagID [row][column];
        }

        if (prevID != targetID) {
            targetSeen = false;
            lastSeenTx = Double.NaN;
            revTimer.reset();
        }

        if (targetID == 0) {
            if (revTimer.milliseconds() > 100) {
                targetSeen = false;
            }
            return;
        }

        LLResult llResult = limelight.getLatestResult();

        if(llResult != null && llResult.isValid()) {
            List<LLResultTypes.FiducialResult> detection = llResult.getFiducialResults();

            for (LLResultTypes.FiducialResult tag : detection) {
                if (tag.getFiducialId() == targetID) {

                    double timeStamp = llResult.getTimestamp();

                    if (timeStamp != lastTimeStamp) {
                        lastTimeStamp = timeStamp;
                        revTimer.reset();
                    }

                    if (revTimer.milliseconds() > 100) {
                        targetSeen = false;
                        return;
                    }
                    tx = tag.getTargetXDegrees();
                    lastSeenTx = tx;

                    targetVisible = true;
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
