package org.firstinspires.ftc.teamcode.Sensor;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class OdometryWheels {

    // At heading 0: robot forward is field +X; robot left is field +Y.
    // The forward-tracking pod belongs in the X port, the strafe pod in the Y port.
    private GoBildaPinpointDriver pinpointDriver;

    public OdometryWheels(HardwareMap hardwareMap) {
        pinpointDriver = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");

        pinpointDriver.setOffsets(-2.080380315, -5.340875984, DistanceUnit.INCH);
        pinpointDriver.setEncoderDirections(
                GoBildaPinpointDriver.EncoderDirection.FORWARD,
                GoBildaPinpointDriver.EncoderDirection.REVERSED
        );
        pinpointDriver.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);

        pinpointDriver.resetPosAndIMU();
    }

    public void Update() {
        pinpointDriver.update();
    }

    public GoBildaPinpointDriver.DeviceStatus getDeviceStatus() {
        return pinpointDriver.getDeviceStatus();
    }

    public boolean isReady() {
        return getDeviceStatus() == GoBildaPinpointDriver.DeviceStatus.READY;
    }

    public double botY() {
        return pinpointDriver.getPosY(DistanceUnit.INCH);
    }

    public double botX() {
        return pinpointDriver.getPosX(DistanceUnit.INCH);
    }

    public double heading() {
        return pinpointDriver.getHeading(AngleUnit.DEGREES);
    }

    public void setPos(double x, double y, double heading) {
        pinpointDriver.setPosition(new org.firstinspires.ftc.robotcore.external.navigation.Pose2D(
                DistanceUnit.INCH,
                x,
                y,
                AngleUnit.DEGREES,
                heading
        ));
    }

    public double MinDist(double goalX, double goalY) {

        double dx = goalX - botX();
        double dy = goalY - botY();

        return Math.hypot(dx, dy);
    }
}
