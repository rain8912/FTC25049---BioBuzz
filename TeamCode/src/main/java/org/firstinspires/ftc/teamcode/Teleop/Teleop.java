package org.firstinspires.ftc.teamcode.Teleop;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

//import org.firstinspires.ftc.teamcode.Sensor.IntakeSensorDetector;
//import org.firstinspires.ftc.teamcode.Sensor.BreakBeam;
import org.firstinspires.ftc.teamcode.Sensor.OdometryWheels;
import org.firstinspires.ftc.teamcode.Servo.FlowerRamp;
import org.firstinspires.ftc.teamcode.Servo.TransferGate;
import org.firstinspires.ftc.teamcode.Teleop.Subsystems.AutoOrientate;
//import org.firstinspires.ftc.teamcode.Teleop.Subsystems.LLTRACKINGAutoOrientate;
import org.firstinspires.ftc.teamcode.Teleop.Subsystems.Intake;
import org.firstinspires.ftc.teamcode.Teleop.Subsystems.MechDrive;
import org.firstinspires.ftc.teamcode.Teleop.Subsystems.Shooter;
import org.firstinspires.ftc.teamcode.Vision.AutonLimeLight;
import org.firstinspires.ftc.teamcode.Vision.LimeLightTracking;

//cd ~/Library/Android/sdk/platform-tools
//./adb connect 192.168.43.1:5555

@Config
@TeleOp(name="Teleop")
public class Teleop extends OpMode {
    private Shooter shooter;
    private boolean circle, RB, LB, bCross, bSqaure, DBU = false;
    private boolean shooterOn, intakeOn, outtakeOn, transfer, ramp, allianceSelection = false;
    private boolean gateOpened = true;
    private boolean shooterIntakePending;
    private MechDrive mechDrive;
    private Intake intake;
    private TransferGate gate;
    private FlowerRamp flowerRamp;
    private LimeLightTracking llTracking;
    private AutonLimeLight autonLimeLight;
//    private LLTRACKINGAutoOrientate orientate;
    private AutoOrientate orientate;
    private OdometryWheels pinpoint;

    private boolean blueAlliance = true;
    private boolean redAlliance = false;

    //    private BreakBeam breakBeam;
//    private LimeLight limeLight;
//    private IntakeSensorDetector colourSensor;
    private final ElapsedTime revTimer = new ElapsedTime();

    @Override
    public void init() {
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        shooter = new Shooter(hardwareMap);
        mechDrive = new MechDrive(hardwareMap);
        intake = new Intake(hardwareMap);
        gate = new TransferGate(hardwareMap);
        flowerRamp = new FlowerRamp(hardwareMap);

        llTracking = new LimeLightTracking(hardwareMap);
        autonLimeLight = new AutonLimeLight(hardwareMap);
//        orientate = new LLTRACKINGAutoOrientate(hardwareMap);
        orientate = new AutoOrientate(hardwareMap);
        pinpoint = new OdometryWheels(hardwareMap);
//        breakBeam = new BreakBeam(hardwareMap);
//        colourSensor = new IntakeSensorDetector(hardwareMap);
//        limeLight = new LimeLight(hardwareMap);
//        limeLight.pipelineSwitch(1);


    }

    public void start() {
        gate.GateClose();
        shooter.standbyShooter();
        flowerRamp.OpenPos();
    }

    public void loop() {

        llTracking.OdomUpdate();
        autonLimeLight.Update();
        shooter.update();
        mechDrive.drive(gamepad1);

//        if (!shooterOn) {
//            mechDrive.drive(gamepad1);
//        } else {
//            orientate.Rotate(blueAlliance);
//        }
        if (shooterOn) {
            orientate.Rotate(blueAlliance);
        }

        if (gamepad1.circle && !circle) {
            shooterOn = !shooterOn;
            circle = true;

            if (shooterOn) {
                shooter.startShooter();
                gateOpened = false;
                shooterIntakePending = false;
            } else {
                shooter.standbyShooter();
                gate.GateClose();
                shooterIntakePending = false;
                intake.StopIntake();
            }
        }
        circle = gamepad1.circle;

        if (shooterOn && !gateOpened && shooter.currentVelo >= shooter.rpmThreshold) {
            gate.GateOpen();
            revTimer.reset();
            shooterIntakePending = true;
            gateOpened = true;
        }

        if (shooterOn && shooterIntakePending && revTimer.milliseconds() >= 500.0) {
            intake.StartIntake();
            shooterIntakePending = false;
        }

//        if (breakBeam.isBeam4Broken() && breakBeam.isBeam3Broken() && breakBeam.isBeam2Broken() && breakBeam.isBeam1Broken()) {
//            intakeOn = false;
//        }

        if (gamepad1.right_bumper && !RB) {
            intakeOn = !intakeOn;
            RB = true;

            if (intakeOn) {
                intake.StartIntake();
            } else {
                intake.StopIntake();
            }
        }
        RB = gamepad1.right_bumper;

        if (gamepad1.left_bumper && !LB) {
            outtakeOn = !outtakeOn;
            LB = true;

            if (outtakeOn) {
                intake.StartOuttake();
            } else {
                intake.StopIntake();
            }
        }
        LB = gamepad1.left_bumper;

        if (gamepad1.dpad_up && !DBU) {
            blueAlliance = !blueAlliance;
            redAlliance = !blueAlliance;
        }
        DBU = gamepad1.dpad_up;

        if (blueAlliance) {
            llTracking.BlueHives();
            autonLimeLight.BlueAuton();
        } else if (redAlliance) {
            llTracking.RedHives();
            autonLimeLight.RedAuton();
        }

        if (gamepad1.dpad_left) {
            pinpoint.setPos(0, 0, 0);
        }

        if (gamepad1.square && !bSqaure) {
            ramp = !ramp;
            bSqaure = true;

            if (ramp) {
                flowerRamp.DownPos();
                intake.StartIntake();
            } else {
                flowerRamp.OpenPos();
                intake.StopIntake();
            }
        }
        bSqaure = gamepad1.square;

//        if (gamepad1.right_bumper && !RB) {
//            gateOn = !gateOn;
//            RB = true;
//
//            if(gateOn) {
//                gate.GateOpen();
//            } else {
//                gate.GateClose();
//            }
//        }
//        RB = gamepad1.right_bumper;


//        if (gamepad1.right_bumper) {
//            limeLight.pipelineSwitch(0);
//        }
//
//        if (gamepad1.left_bumper) {
//            limeLight.pipelineSwitch(1);
//        }


//        telemetry.addData("Tag Count", limeLight.getTagCount());
//        telemetry.addData("Target X", limeLight.aprilx());
//        telemetry.addData("Target Y", limeLight.aprily());
//        telemetry.addData("Target A", limeLight.aprila());
//        telemetry.addData("Pollen Detection", limeLight.detectPollen());
//        telemetry.addData("pollen X", limeLight.pollenX());
//        telemetry.addData("pollen A", limeLight.pollenA());
//        telemetry.addData("Intake Pollen Detected", colourSensor.detectedPollen(telemetry));
//        telemetry.addData("gateOpened", gateOpened);
//        telemetry.addData("shooterOn", shooterOn);
//        telemetry.addData("revTimer (ms)", (int) revTimer.milliseconds());
//        telemetry.addData("Selected alliance",
//                allianceSelected ? (blueAlliance ? "Blue" : "Red") : "Not selected");
//        telemetry.addData("Shooter PIDF status", shooter.pidfStatus);
//        telemetry.addData("Shooter RPM error", shooter.rpmError);
//        telemetry.addData("Shooter motor power", shooter.commandedPower);
//        telemetry.addData("currentVelo", shooter.currentVelo);
//        telemetry.addData("targetVelo", shooter.sConfig.targetVelo);
//        telemetry.addData("Kf", shooter.sConfig.kF);
//        telemetry.addData("Ks", shooter.sConfig.kS);
//        telemetry.addData("Kd", shooter.sConfig.kD);
//        telemetry.addData("Kp", shooter.sConfig.kP);
//        telemetry.addData("Ki", shooter.sConfig.kI);
//        telemetry.addData("Integral power limit", shooter.sConfig.integralPowerLimit);
//
//        telemetry.addData("dist", dist);

        telemetry.addData("Alliance:", blueAlliance ? "Blue" : "Red");

        telemetry.addData("Shooter Target Velocity", shooter.sConfig.targetVelo);
        telemetry.addData("Shooter Velocity", shooter.currentVelo);
        telemetry.addData("Velocity Threshold", shooter.rpmThreshold);

//        telemetry.addData("Teleop Tracking ID:", llTracking.targetID);
//        telemetry.addData("Teleop Target X Displacement:", llTracking.tx);

//        telemetry.addData("Column", llTracking.getColumn(llTracking.botX()));
//        telemetry.addData("Row", llTracking.getRow(llTracking.botY()));

        telemetry.addData("Selected Tag", blueAlliance ? autonLimeLight.blueID : autonLimeLight.redID);
        telemetry.addData("Target Visible", autonLimeLight.targetVisible);
        telemetry.addData("Auton Target X Displacement:", autonLimeLight.tx);

//        telemetry.addData("Teleop Pinpoint X (Inch)", llTracking.botX());
//        telemetry.addData("Teleop Pinpoint Y (Inch)", llTracking.botY());
//        telemetry.addData("Teleop Pinpoint heading (deg)", llTracking.botHeading());
        telemetry.addData("Auton Pinpoint X (Inch)", autonLimeLight.botX());
        telemetry.addData("Auton Pinpoint Y (Inch)", autonLimeLight.botY());
        telemetry.addData("Auton Pinpoint heading (deg)", autonLimeLight.botHeading());

        telemetry.update();
    }

//    @Override
//    public void stop() {
//        if (autoOrientation != null) {
//            autoOrientation.stop();
//        }
//        if (shooter != null) {
//            shooter.stopShoot();
//        }
//    }
}