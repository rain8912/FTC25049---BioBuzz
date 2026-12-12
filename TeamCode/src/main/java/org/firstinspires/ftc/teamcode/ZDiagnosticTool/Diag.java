//package org.firstinspires.ftc.teamcode.ZDiagnosticTool;
//
//import com.qualcomm.robotcore.hardware.HardwareMap;
//import com.qualcomm.robotcore.hardware.VoltageSensor;
//import com.qualcomm.robotcore.util.RobotLog;
//
//public class Diag {
//    public double minVoltage = Double.NaN;
//    public double maxVoltage = Double.NaN;
//    public double avgVoltage = Double.NaN;
//    public double currentVoltage = Double.NaN;
//
//    private final HardwareMap hardwareMap;
//    private long voltageSampleCount;
//    private double voltageSampleTotal;
//
//    public Diagnostic(HardwareMap hardwareMap) {
//        this.hardwareMap = hardwareMap;
//    }
//
//    /** Read the voltage sensors once. Call repeatedly from the OpMode loop. */
//    public void Update() {
//        double lowestValidReading = Double.POSITIVE_INFINITY;
//
//        for (VoltageSensor sensor : hardwareMap.voltageSensor) {
//            double reading = sensor.getVoltage();
//            if (Double.isFinite(reading) && reading > 0.0) {
//                lowestValidReading = Math.min(lowestValidReading, reading);
//            }
//        }
//
//        if (!Double.isFinite(lowestValidReading)) {
//            currentVoltage = Double.NaN;
//            return;
//        }
//
//        currentVoltage = lowestValidReading;
//        minVoltage = voltageSampleCount == 0
//                ? currentVoltage
//                : Math.min(minVoltage, currentVoltage);
//        maxVoltage = voltageSampleCount == 0
//                ? currentVoltage
//                : Math.max(maxVoltage, currentVoltage);
//
//        voltageSampleTotal += currentVoltage;
//        voltageSampleCount++;
//        avgVoltage = voltageSampleTotal / voltageSampleCount;
//    }
//
//    /** Log a snapshot on demand; avoid calling this every OpMode loop. */
//    public void LogVoltageSummary() {
//        RobotLog.ii("Diagnostic", "Battery current: %.2f V", currentVoltage);
//        RobotLog.ii("Diagnostic", "Battery min: %.2f V", minVoltage);
//        RobotLog.ii("Diagnostic", "Battery max: %.2f V", maxVoltage);
//        RobotLog.ii("Diagnostic", "Battery average: %.2f V", avgVoltage);
//    }
//}
