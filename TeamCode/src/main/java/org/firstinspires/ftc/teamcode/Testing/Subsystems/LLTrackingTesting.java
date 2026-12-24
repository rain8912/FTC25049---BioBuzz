//package org.firstinspires.ftc.teamcode.Testing.Subsystems;

//import com.qualcomm.hardware.limelightvision.LLResult;
//import com.qualcomm.hardware.limelightvision.LLResultTypes;
//import com.qualcomm.hardware.limelightvision.Limelight3A;
//import com.qualcomm.robotcore.hardware.HardwareMap;

//import java.util.List;

//public class LLTrackingTesting {
//    private final Limelight3A limeLight;
//    private final OdometryTesting odometry;

//    private final int[][] blueID = {
//            {42, 43, 43, 44, 45},
//            {42, 43, 43, 44, 45},
//            {0, 0, 0, 0, 0},
//            {41, 40, 40, 39, 38},
//            {41, 40, 40, 39, 38}
//    };

//    private final int[][] redID = {
//            {30, 31, 32, 32, 33},
//            {30, 31, 32, 32, 33},
//            {0, 0, 0, 0, 0},
//            {34, 35, 36, 36, 37},
//            {34, 35, 36, 36, 37}
//    };

//    private double minX;
//    private double maxX;
//    private double minY;
//    private double maxY;
//    private boolean fieldBoundsConfigured;

//    private int targetId = -1;
//    private double txDegrees = Double.NaN;
//    private boolean targetVisible;

//    public LLTrackingTesting(HardwareMap hardwareMap) {
//        this(hardwareMap, new OdometryTesting(hardwareMap),
//                Double.NaN, Double.NaN, Double.NaN, Double.NaN);
//    }

//    public LLTrackingTesting(
//            HardwareMap hardwareMap,
//            double minX,
//            double maxX,
//            double minY,
//            double maxY
//    ) {
//        this(hardwareMap, new OdometryTesting(hardwareMap), minX, maxX, minY, maxY);
//    }

//    public LLTrackingTesting(
//            HardwareMap hardwareMap,
//            OdometryTesting odometry,
//            double minX,
//            double maxX,
//            double minY,
//            double maxY
//    ) {
//        this.odometry = odometry;
//        setFieldBounds(minX, maxX, minY, maxY);

//        limeLight = hardwareMap.get(Limelight3A.class, "limelight");
//        limeLight.setPollRateHz(100);
//        limeLight.pipelineSwitch(0);
//        limeLight.start();
//    }

//    /**
//     * Bounds use millimeters, matching OdometryTesting. Invalid or unmeasured bounds
//     * leave the tracker disabled so it cannot select a guessed zone.
//     */
//    public void setFieldBounds(double minX, double maxX, double minY, double maxY) {
//        this.minX = minX;
//        this.maxX = maxX;
//        this.minY = minY;
//        this.maxY = maxY;
//        fieldBoundsConfigured =
//                isFinite(minX) && isFinite(maxX) && isFinite(minY) && isFinite(maxY)
//                        && maxX > minX && maxY > minY;
//        clearTarget();
//    }

//    /**
//     * Updates odometry and reports whether the expected alliance tag for the robot's
//     * current zone is visible.
//     */
//    public boolean update(boolean blueAlliance) {
//        clearTarget();

//        if (!fieldBoundsConfigured) {
//            return false;
//        }

//        odometry.Update();

//        int column = getColumn(odometry.getX());
//        int row = getRow(odometry.getY());
//        if (row < 0 || row > 4 || row == 2 || column < 0 || column > 4) {
//            return false;
//        }

//        int[][] allianceTagIds = blueAlliance ? blueID : redID;
//        int selectedTagId = allianceTagIds[row][column];
//        if (selectedTagId == 0) {
//            return false;
//        }

//        LLResult result = limeLight.getLatestResult();
//        if (result == null || !result.isValid()) {
//            return false;
//        }

//        List<LLResultTypes.FiducialResult> detections = result.getFiducialResults();
//        if (detections == null) {
//            return false;
//        }

//        for (LLResultTypes.FiducialResult tag : detections) {
//            if (tag.getFiducialId() == selectedTagId) {
//                targetId = selectedTagId;
//                txDegrees = tag.getTargetXDegrees();
//                targetVisible = true;
//                return true;
//            }
//        }

//        return false;
//    }

//    public int getColumn(double x) {
//        return getZoneIndex(x, minX, maxX);
//    }

//    public int getRow(double y) {
//        return getZoneIndex(y, minY, maxY);
//    }

//    public boolean isFieldBoundsConfigured() {
//        return fieldBoundsConfigured;
//    }

//    public boolean isTargetVisible() {
//        return targetVisible;
//    }

//    public int getTargetId() {
//        return targetId;
//    }

//    /**
//     * Returns Limelight's signed horizontal angle in degrees. This value is NaN unless
//     * the most recent update found the selected tag; check isTargetVisible() first.
//     */
//    public double getTxDegrees() {
//        return txDegrees;
//    }

//    public void BlueHives() {
//        update(true);
//    }

//    public void RedHives() {
//        update(false);
//    }

//    public void stop() {
//        limeLight.stop();
//        clearTarget();
//    }

//    private void clearTarget() {
//        targetId = -1;
//        txDegrees = Double.NaN;
//        targetVisible = false;
//    }

//    private static int getZoneIndex(double value, double min, double max) {
//        if (!isFinite(value) || !isFinite(min) || !isFinite(max)
//                || max <= min || value < min || value > max) {
//            return -1;
//        }

//        if (value == max) {
//            return 4;
//        }

//        int index = (int) (((value - min) / (max - min)) * 5.0);
//        return index >= 0 && index < 5 ? index : -1;
//    }

//    private static boolean isFinite(double value) {
//        return !Double.isNaN(value) && !Double.isInfinite(value);
//    }
//}
