package org.firstinspires.ftc.teamcode.Sensor;

import com.acmerobotics.dashboard.config.Config;

/**
 * Inches from the midpoint of the four drive wheels. Intake is forward.
 * CAD estimates for the Main Assembly. Verify against the assembled robot.
 */
@Config
public final class RobotGeometry {
    private RobotGeometry() { }

    // Pinpoint samples these at INIT. Left and forward are positive.
    public static double xPodLeftIn = 2.38;
    public static double yPodForwardIn = -6.26;

    // Center of the 90-tooth turret gear, in the chassis frame.
    public static double pivotForwardIn = 1.98;
    public static double pivotLeftIn = 0.04;

    // Center to the right intake shaft end and the rear plate at the start.
    public static double startRightIn = 7.39;
    public static double startRearIn = 7.24;

    // Keep the team's field grid and HIVE coordinates in the same frame.
    public static final double FIELD_SIZE_IN = 144.0;

    public static double startX(boolean blue) {
        return blue ? FIELD_SIZE_IN - startRightIn : startRightIn;
    }

    public static double startY(boolean blue) {
        return blue ? startRearIn : FIELD_SIZE_IN - startRearIn;
    }

    public static double startHeading(boolean blue) {
        return blue ? 90.0 : 270.0;
    }
}
