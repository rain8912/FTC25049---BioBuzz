package org.firstinspires.ftc.teamcode.ZDiagnosticTool;

//import com.qualcomm.hardware.lynx.commands.LynxCommand;


import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.RobotLog;

public class Diagnostic {
    public double minVoltage, maxVoltage, currentVoltage;
    public double totalNumberVoltage, sumVoltage, avgVoltage = 0;

    public double firstV = 14;
    public final HardwareMap hardwareMap;

    public Diagnostic(HardwareMap hardwareMap) {
        this.hardwareMap = hardwareMap;
    }

    public double CurrentVoltage() {
        for (VoltageSensor sensor : hardwareMap.voltageSensor) {
            currentVoltage = sensor.getVoltage();
        }
        return currentVoltage;
    }

    public double MinVoltage() {
        return Math.min(firstV, currentVoltage);
    }
    public double MaxVoltage() {
        return Math.max(maxVoltage, currentVoltage);
    }

    public double AverageVoltage() {
        for (VoltageSensor sensor : hardwareMap.voltageSensor) {
            double value = sensor.getVoltage();

            sumVoltage += value;
            totalNumberVoltage++;

            avgVoltage = (sumVoltage / totalNumberVoltage);
        }
        return avgVoltage;
    }

    public void Update() {

        for (VoltageSensor sensor : hardwareMap.voltageSensor) {
            double reading = sensor.getVoltage();
        }

        RobotLog.ii("Diagnostic: ", "Battery Max Voltage: ", MaxVoltage());
        RobotLog.ii("Diagnostic: ", "Battery Min Voltage: ", MinVoltage());
        RobotLog.ii("Diagnostic: ", "Battery Avg Voltage", AverageVoltage());
    }
}