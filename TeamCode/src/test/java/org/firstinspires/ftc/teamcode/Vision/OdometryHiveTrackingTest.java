package org.firstinspires.ftc.teamcode.Vision;

import org.firstinspires.ftc.teamcode.Sensor.RobotGeometry;
import org.junit.Test;

import static org.junit.Assert.*;

public class OdometryHiveTrackingTest {
    private static final double EPS = 1e-8;
    private final OdometryHiveTracking aim = new OdometryHiveTracking();
    private final double forward = RobotGeometry.pivotForwardIn;
    private final double left = RobotGeometry.pivotLeftIn;

    @Test public void pivotRotatesWithChassis() {
        double[][] cases = {
                {0, forward, left}, {90, -left, forward},
                {180, -forward, -left}, {270, left, -forward}, {-90, left, -forward}
        };
        for (double[] pose : cases) {
            aim.update(25, 40, pose[0], false);
            assertEquals(25 + pose[1], aim.pivotX, EPS);
            assertEquals(40 + pose[2], aim.pivotY, EPS);
        }
    }

    @Test public void fixedPivotHalfTurnKeepsRedBearingAndRange() {
        aim.update(10 - forward, 14 - left, 0, false);
        assertEquals(59.25, aim.goalX, EPS);
        assertEquals(56, aim.goalY, EPS);
        assertEquals(Math.hypot(49.25, 42), aim.distance, EPS);
        assertEquals(Math.toDegrees(Math.atan2(42, 49.25)), aim.fieldBearing, EPS);
        double distance = aim.distance, bearing = aim.turretBearing;
        aim.update(10 + forward, 14 + left, 180, false);
        assertEquals(distance, aim.distance, EPS);
        assertEquals(bearing, aim.fieldBearing, EPS);
        assertEquals(bearing - 180, aim.turretBearing, EPS);
    }

    @Test public void cellChoiceUsesChassisEvenWhenPivotCrossesMidfield() {
        aim.update(30, 71.9, 90, true);
        assertTrue(aim.pivotY > 72);
        assertEquals(84.75, aim.goalX, EPS);
        assertEquals(56, aim.goalY, EPS);
        aim.update(30, 72, -90, false);
        assertTrue(aim.pivotY < 72);
        assertEquals(59.25, aim.goalX, EPS);
        assertEquals(88, aim.goalY, EPS);
    }

    @Test public void chassisFallbackAccountsForStoppedTurretAndMultipleTurns() {
        // Facing south with the HIVE directly east of the pivot.
        aim.update(20 - left, 56 + forward, -90, false);
        assertEquals(90, aim.chassisError(0), EPS);
        assertEquals(0, aim.chassisError(90), EPS);
        assertEquals(-52.93, aim.chassisError(142.93), EPS);
        assertEquals(-1, aim.chassisError(451), EPS);
        assertEquals(1, aim.chassisError(-271), EPS);
    }

    @Test public void startPoseIsMirroredAndUsesWallClearances() {
        assertEquals(144 - RobotGeometry.startRightIn, RobotGeometry.startX(true), EPS);
        assertEquals(RobotGeometry.startRearIn, RobotGeometry.startY(true), EPS);
        assertEquals(RobotGeometry.startRightIn, RobotGeometry.startX(false), EPS);
        assertEquals(144 - RobotGeometry.startRearIn, RobotGeometry.startY(false), EPS);
        assertEquals(90, RobotGeometry.startHeading(true), EPS);
        assertEquals(270, RobotGeometry.startHeading(false), EPS);
    }

    @Test public void invalidPoseAndCoincidentTargetCannotAlign() {
        aim.update(30, 10, 0, false);
        assertTrue(aim.isValid());
        aim.update(30, 10, Double.NaN, false);
        assertFalse(aim.isValid());
        assertTrue(Double.isNaN(aim.chassisError(0)));
        aim.update(59.25 - forward, 56 - left, 0, false);
        assertFalse(aim.isValid());
        assertTrue(Double.isNaN(aim.turretBearing));
    }
}
