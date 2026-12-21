package org.firstinspires.ftc.teamcode.Vision;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Sensor.OdometryWheels;

import java.util.List;

public class SimpleLimeLight {

    private Limelight3A limelight;
    private OdometryWheels pinpoint;


    public int[] blueTags = {43, 40};
    public int[] redTags = {35, 32};
    public double tx;
    public double x, y, heading;
    public int blueID, redID;

    public boolean targetVisible;

    public double hiveX = 58.1;
    public double hiveY = 87.5;

    public SimpleLimeLight(HardwareMap hardwareMap) {
        limelight = hardwareMap.get(Limelight3A.class,"limelight");
        pinpoint = new OdometryWheels(hardwareMap);

        limelight.setPollRateHz(100);
        limelight.pipelineSwitch(0);
    }

    public void sLLStart() {
        limelight.start();
    }

    public void Update() {
        pinpoint.Update();

        double botX = pinpoint.GetXPos();
        double botY = pinpoint.GetYPos();
        double botHeading = pinpoint.heading();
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

//where bolton auto left off at
    public int RedTagSelector() {
        if (botY() >= 53) {
            redID = 31;
        } else if (botY() <= 53) {
            redID = 36;
        }
        return redID;
    }
    public int BlueTagSelector() {
        if (botY() >= 51) {
            blueID = 39;
        } else if (botY() <= 51) {
            blueID = 44;
        }
        return blueID;
    }
    public void RedAlliance() {
        redID = RedTagSelector();
        UpdateTarget(redID);
    }
    public void BlueAlliance() {
        blueID = BlueTagSelector();
        UpdateTarget(blueID);
    }

    public void UpdateTarget(int selectedID) {
        tx = Double.NaN;
        targetVisible = false;

        LLResult llResult = limelight.getLatestResult();

        if (llResult != null && llResult.isValid()) {
            List<LLResultTypes.FiducialResult> detection = llResult.getFiducialResults();
            for (LLResultTypes.FiducialResult april : detection) {
                if (april.getFiducialId() == selectedID) {
                    targetVisible = true;
                    tx = april.getTargetXDegrees();
                    return;
                }
            }
        }
    }

    public double MinDist() {
        return Math.hypot(botX() - hiveX, botY() - hiveY);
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