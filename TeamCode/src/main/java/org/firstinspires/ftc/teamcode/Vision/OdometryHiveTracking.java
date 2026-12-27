package org.firstinspires.ftc.teamcode.Vision;

import org.firstinspires.ftc.teamcode.Sensor.RobotGeometry;

/** One stationary shot calculation shared by both aiming modes and the shooter tuner. */
public final class OdometryHiveTracking {
    public double pivotX, pivotY, goalX, goalY;
    public double distance, fieldBearing, turretBearing;

    public void update(double centerX, double centerY, double headingDeg, boolean blue) {
        // Turning in place must not switch cells when the pivot crosses midfield.
        goalX = blue ? 84.75 : 59.25;
        goalY = centerY >= RobotGeometry.FIELD_SIZE_IN / 2.0 ? 88.0 : 56.0;

        double heading = Math.toRadians(headingDeg);
        double cos = Math.cos(heading), sin = Math.sin(heading);
        double forward = RobotGeometry.pivotForwardIn, left = RobotGeometry.pivotLeftIn;
        pivotX = centerX + forward * cos - left * sin;
        pivotY = centerY + forward * sin + left * cos;

        double dx = goalX - pivotX, dy = goalY - pivotY;
        distance = Math.hypot(dx, dy);
        fieldBearing = isValid() ? Math.toDegrees(Math.atan2(dy, dx)) : Double.NaN;
        turretBearing = fieldBearing - headingDeg;
    }

    public boolean isValid() {
        return Double.isFinite(distance) && distance > 0.01;
    }

    // A stopped turret can be at any encoder angle when the chassis takes over.
    public double chassisError(double turretAngleDeg) {
        double error = (turretBearing - turretAngleDeg) % 360.0;
        if (error > 180.0) return error - 360.0;
        if (error <= -180.0) return error + 360.0;
        return error;
    }
}
