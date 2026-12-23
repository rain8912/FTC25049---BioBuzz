package org.firstinspires.ftc.teamcode.Vision;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Sensor.OdometryWheels;

import java.util.List;

public class LimeLightTracking {

    private Limelight3A limelight;
    private OdometryWheels pinpoint;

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

    public LimeLightTracking(HardwareMap hardwareMap) {
        limelight = hardwareMap.get(Limelight3A.class,"limelight");
        pinpoint = new OdometryWheels(hardwareMap);

        limelight.setPollRateHz(100);
        limelight.pipelineSwitch(0);
        limelight.start();
    }

    public void OdomUpdate() {
        pinpoint.Update();
    }

    public void Update(boolean blueAlliance) {
        ZoneFinder(botX(), botY());
        FindTags(blueAlliance ? blueIDS : redIDS);
    }

    public double botX() {
        return x = pinpoint.GetXPos();
    }
    public double botY() {
        return y = pinpoint.GetYPos();
    }
    public double botHeading() {
        return heading = pinpoint.heading();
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

    public void ZoneFinder(double botX, double botY) {

        column = getColumn(botX);
        row = getRow(botY);
    }
    public int ZoneFinderX() {
        return column;
    }
    public int ZoneFinderY() {
        return row;
    }

    public void BlueHives() {
        FindTags(blueIDS);
    }

    public void RedHives() {
        FindTags(redIDS);
    }

    public void FindTags(int[][] allianceTagID) {

        targetID = -1;
        tx = Double.NaN;
        targetVisible = false;

        if (row < 0 || row > 5 || row == 2 || row == 3) {
            return;
        }

        if (column < 0 || column > 5) {
            return;
        }

        int ID = allianceTagID [row][column];
        if (ID == 0) {
            return;
        }

        LLResult llResult = limelight.getLatestResult();

        if(llResult != null && llResult.isValid()) {
            List<LLResultTypes.FiducialResult> detection = llResult.getFiducialResults();

            for (LLResultTypes.FiducialResult tag : detection) {
                if (tag.getFiducialId() == ID) {
                    targetID = tag.getFiducialId();
                    tx = tag.getTargetXDegrees();
                    targetVisible = true;
                    return;
                }
            }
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
