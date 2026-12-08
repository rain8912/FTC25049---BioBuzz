package org.firstinspires.ftc.teamcode.ZDiagnosticTool;

//import com.qualcomm.hardware.lynx.commands.LynxCommand;


import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.RobotLog;

import java.util.ArrayList;
import java.util.List;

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
        int VTime = 0;
        boolean minloop =true;
        ArrayList<Double> volts = new ArrayList<>();
        while(minloop) {
            while (VTime <= 20) {
                volts.add(currentVoltage);
                int i = VTime++;
            }
            for (int i = 1; i < volts.size(); i++) {
                if (volts.get(i) < minVoltage) {
                    minVoltage = (double) volts.get(i);
                }
            }
            return minVoltage;
        }
    return  minVoltage;
    }
    public double MaxVoltage() {
        int VTime = 0;
        boolean maxloop =true;
        ArrayList<Double> volts = new ArrayList<>();
        while(maxloop) {
            while (VTime <= 20) {
                volts.add(currentVoltage);
                int i = VTime++;
            }
            for (int i = 1; i < volts.size(); i++) {
                if (volts.get(i) > maxVoltage) {
                    maxVoltage = (double) volts.get(i);
                }
            }
            return maxVoltage;
        }
        return  maxVoltage;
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