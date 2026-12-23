package org.firstinspires.ftc.teamcode.Vision;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Sensor.OdometryWheels;

public class OdometryHiveTracking {

//    public OdometryWheels pinpoint;
//
//    public double botX, botY, heading, goalX, goalY, goalXOffset, goalYOffset;
//
//    public double minY = 5.340875984;
//    public double minX = 2.080380315;
//    public double maxY = 138.659124016;
//    public double maxX = 141.919619685;
//
//    public int column, row;
//
//    public OdometryHiveTracking(HardwareMap hardwareMap) {
//        pinpoint = new OdometryWheels(hardwareMap);
//    }
//
//    public void odomUpdate() {
//        pinpoint.Update();
//    }
//
//    public double BotX() {
//        return botX = pinpoint.GetYPos();
//    }
//
//    public double BotY() {
//        return botY = pinpoint.GetXPos();
//    }
//
//    public double BotHeading() {
//        return heading = pinpoint.heading();
//    }
//
//    public double getColumn(double botX) {
//
//        double columnSize = (maxX - minX) / 5;
//        int column = (int) ((botX - minX) / columnSize);
//
//        return Math.min(column, 4);
//    }
//
//    public double getRow(double botY) {
//
//        double rowSize = (maxY - minY) / 5;
//        int row = (int) ((botY - minY) / rowSize);
//
//        return Math.min(row, 4);
//    }
//
//    public double GoalX(boolean blueAlliance) {
//
//        if (blueAlliance && botY >= 72) {
//            goalX = 84.0;
//        } else if (blueAlliance && botY < 72) {
//            goalX = 84.0;
//        } else if (!blueAlliance && botY >= 72) {
//            goalX = 57.5;
//        } else if (!blueAlliance && botY < 72) {
//            goalX = 57.5;
//        }
//
//        return goalX;
//    }
//
//    public double GoalY(boolean blueAlliance) {
//
//        if (blueAlliance && botY >= 72) {
//            goalY = 88.6;
//        } else if (blueAlliance && botY < 72) {
//            goalY = 53.5;
//        } else if (!blueAlliance && botY >= 72) {
//            goalY = 87.5;
//        } else if (!blueAlliance && botY < 72) {
//            goalY = 52.5;
//        }
//
//        return goalY;
//    }
//
//    public double Displacement() {
//
//        double dx = goalX - botX;
//        double dy = goalY - botY;
//
//        double targetAngle = Math.atan2(dx, dy);
//
//        return Math.toDegrees(targetAngle);
//    }
}
