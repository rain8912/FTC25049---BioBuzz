package org.firstinspires.ftc.teamcode.Vision;

public class OdometryHiveTracking {

    public double Displacement(double goalX, double goalY, double botX, double botY) {

        double dx = goalX - botX;
        double dy = goalY - botY;

        double targetAngle = Math.atan2(dx, dy);

        return Math.toDegrees(targetAngle);
    }
}
