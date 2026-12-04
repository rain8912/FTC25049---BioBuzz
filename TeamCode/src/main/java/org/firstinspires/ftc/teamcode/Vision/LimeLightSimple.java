package org.firstinspires.ftc.teamcode.Vision;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import java.util.List;

public class LimeLightSimple {
    private final Limelight3A limelight;
    private double tx = Double.NaN;
    private int targetId = -1;

    public LimeLightSimple(HardwareMap hardwareMap) {
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.setPollRateHz(100);
        limelight.pipelineSwitch(1);
        limelight.start();
    }

    /**
     * Returns tx in degrees for the visible alliance tag closest to the image center.
     * Blue alliance tags: 40 and 44. Red alliance tags: 32 and 35.
     * Returns NaN when neither alliance tag is visible.
     */
    public double getTx(boolean isBlueAlliance) {
        tx = Double.NaN;
        targetId = -1;

        LLResult result = limelight.getLatestResult();
        if (result == null || !result.isValid()) {
            return tx;
        }

        List<LLResultTypes.FiducialResult> detections = result.getFiducialResults();
        if (detections == null) {
            return tx;
        }

        int firstTagId = isBlueAlliance ? 40 : 32;
        int secondTagId = isBlueAlliance ? 44 : 35;

        for (LLResultTypes.FiducialResult tag : detections) {
            int id = tag.getFiducialId();
            if (id != firstTagId && id != secondTagId) {
                continue;
            }

            double candidateTx = tag.getTargetXDegrees();
            if (Double.isNaN(candidateTx) || Double.isInfinite(candidateTx)) {
                continue;
            }

            if (targetId == -1 || Math.abs(candidateTx) < Math.abs(tx)) {
                targetId = id;
                tx = candidateTx;
            }
        }

        return tx;
    }

    /** Returns the ID selected by the most recent getTx() call, or -1 if none was found. */
    public int getTargetId() {
        return targetId;
    }

    public void stop() {
        limelight.stop();
        tx = Double.NaN;
        targetId = -1;
    }
}
