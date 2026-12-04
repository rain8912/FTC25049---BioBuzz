package org.firstinspires.ftc.teamcode.pedro;
import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
public class Constants {
    public static MecanumConfig driveConfig = new MecanumConfig(
            c -> {
                c.frontLeftName.set("frontLeftMotor");
                c.backLeftName.set("backLeftMotor");
                c.frontRightName.set("frontRightMotor");
                c.backRightName.set("backRightMotor");
                c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
                c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
                c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
                c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
                c.manualBrakeMode.set(true);
            }
    );

    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(-2.080380315);
        c.yPodOffset.set(-5.340875984);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });
}

//
//    public static ForesightConfig foresightConfig = new ForesightConfig(
//            c -> {
//                Controller primaryTranslationalForward = Controller.proportional(0.1);
//                Controller secondaryTranslationalForward = Controller.proportional(0.05);
//                Controller primaryTranslationalLateral = Controller.proportional(0.1);
//                Controller secondaryTranslationalLateral = Controller.proportional(0.05);
//
//                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
//                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));
//
//                c.coast.set(Controller.proportionalFeedforward(0.015));
//                c.brake.set(Controller.proportionalFeedforward(0.015));
//
//                c.headingFeedback.set(Controller.proportional(2.0));
//                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.0, 0.0));
//
//                c.linearBrakeCoefficients.set(Matrix.diag(0.0, 0.0));
//                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0, 0.0));
//
//                c.maxAchievableForwardVelocity.set(60.0);
//                c.maxAchievableStrafeVelocity.set(50.0);
//                c.naturalForwardDeceleration.set(40.0);
//                c.naturalStrafeDeceleration.set(35.0);
//            }
//    );
//
//    public static Follower create(HardwareMap h) {
//        // return new Follower(Drivetrain, Localizer, Foresight);
//
//        return new Follower(
//                new Mecanum(h, driveConfig),
//                new PinpointLocalizer(h, localizerConfig),
//                new Foresight(h, foresightConfig)
//        );
//    }
//}
//
