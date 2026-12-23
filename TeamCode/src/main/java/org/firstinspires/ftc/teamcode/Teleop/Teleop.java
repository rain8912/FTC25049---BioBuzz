package org.firstinspires.ftc.teamcode.Teleop;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.arcrobotics.ftclib.kinematics.Odometry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

//import org.firstinspires.ftc.teamcode.Sensor.IntakeSensorDetector;
import org.firstinspires.ftc.teamcode.Auton.AutonAutoOrientate;
import org.firstinspires.ftc.teamcode.Sensor.BreakBeam;
import org.firstinspires.ftc.teamcode.Sensor.OdometryWheels;
import org.firstinspires.ftc.teamcode.Sensor.RGBIndicator;
import org.firstinspires.ftc.teamcode.Servo.AdjustableHood;
import org.firstinspires.ftc.teamcode.Servo.FlowerRamp;
import org.firstinspires.ftc.teamcode.Servo.TransferGate;
import org.firstinspires.ftc.teamcode.Teleop.Subsystems.AutoOrientate;
//import org.firstinspires.ftc.teamcode.Teleop.Subsystems.LLTRACKINGAutoOrientate;
import org.firstinspires.ftc.teamcode.Teleop.Subsystems.Intake;
import org.firstinspires.ftc.teamcode.Teleop.Subsystems.MechDrive;
import org.firstinspires.ftc.teamcode.Teleop.Subsystems.Shooter;
import org.firstinspires.ftc.teamcode.Teleop.Subsystems.Turret;
import org.firstinspires.ftc.teamcode.Vision.OdometryHiveTracking;
import org.firstinspires.ftc.teamcode.Vision.SimpleLimeLight;
import org.firstinspires.ftc.teamcode.Vision.LimeLightTracking;

//cd ~/Library/Android/sdk/platform-tools
//./adb connect 192.168.43.1:5555

//https://nextftc.dev/hardware/actuators/rgb-indicator/

//make alliance switch during init phase

@Config
@TeleOp(name="Teleop")
public class Teleop extends OpMode {
    private Shooter shooter;
    private MechDrive mechDrive;
    private Intake intake;
    private TransferGate gate;
    private FlowerRamp flowerRamp;
    private LimeLightTracking llTracking;
    private SimpleLimeLight simpleLimeLight;
    private AutoOrientate orientate;
    private OdometryWheels pinpoint;
    private RGBIndicator rgb;
    private BreakBeam breakBeam;
    private AdjustableHood hood;
    private OdometryHiveTracking odometryHiveTracking;
    private Turret turret;

    private boolean circle, RB, LB, bCross, bSqaure, DBU, DBR, DBL, LTP, RTP = false;
    private boolean shooterOn, intakeOn, outtakeOn, transfer, ramp, allianceSelection, aligned = false;
    public double goalX, goalY;
    private boolean gateOpened = true;
    private boolean shooterIntakePending;

    private boolean blueAlliance = true;
    private boolean redAlliance = false;

    private boolean sLL = false;
    private boolean gLL = true;

    private boolean AO = false;
    private boolean TT = true;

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
        simpleLimeLight = new SimpleLimeLight(hardwareMap);
        orientate = new AutoOrientate(hardwareMap, llTracking, simpleLimeLight);
        pinpoint = new OdometryWheels(hardwareMap);
//        odometryHiveTracking = new OdometryHiveTracking(hardwareMap);
        turret = new Turret(hardwareMap);
//        breakBeam = new BreakBeam(hardwareMap);
//        hood = new AdjustableHood(hardwareMap);
        rgb = new RGBIndicator();

//        colourSensor = new IntakeSensorDetector(hardwareMap);
//        limeLight = new LimeLight(hardwareMap);
//        limeLight.pipelineSwitch(1);
    }

    public void start() {
        gate.GateClose();
        shooter.standbyShooter();
        flowerRamp.OpenPos();
//        hood.LowestPos();
//        flowerRamp.DownPos();
    }

    public void loop() {

        mechDrive.drive(gamepad1);
        pinpoint.Update();

//        odometryHiveTracking.odomUpdate();
//        odometryHiveTracking.BotX();
//        odometryHiveTracking.BotY();
//        odometryHiveTracking.BotHeading();

        turret.Update();

        //velocity +50 using right dpad
//        if (gamepad1.dpad_right && !DBR) {
//            shooter.sConfig.targetVelo += 50;
//            shooter.rpmThreshold = shooter.sConfig.targetVelo - shooter.sConfig.minimumTargetError;
//            if (shooterOn) {
//                shooter.startShooter();
//            } else {
//                shooter.standbyShooter();
//            }
//        }
//        DBR = gamepad1.dpad_right;

        //velocity -50 using left dpad
//        if (gamepad1.dpad_left && !DBL) {
//            shooter.sConfig.targetVelo = Math.max(0.0, shooter.sConfig.targetVelo - 50);
//            shooter.rpmThreshold = shooter.sConfig.targetVelo - shooter.sConfig.minimumTargetError;
//            if (shooterOn) {
//                shooter.startShooter();
//            } else {
//                shooter.standbyShooter();
//            }
//        }
//        DBL = gamepad1.dpad_left;

        //rpmComp goals
        if (blueAlliance && pinpoint.GetYPos() >= 72) {
            goalX = 84.0;
            goalY = 88.6;
        } else if (blueAlliance && pinpoint.GetYPos() < 72) {
            goalX = 84.0;
            goalY = 53.5;
        } else if (!blueAlliance && pinpoint.GetYPos() >= 72) {
            goalX = 61.6;
            goalY = 100.5;
        } else if (!blueAlliance && pinpoint.GetYPos() < 72) {
            goalX = 57.5;
            goalY = 52.5;
        }

        //rpmComp, llTracking updates, simpleLL updates
        if (gLL && AO) {
            llTracking.OdomUpdate();
            llTracking.Update(blueAlliance);
            shooter.setDistanceTarget(llTracking.botX(), llTracking.botY(), goalX, goalY, shooterOn);
        } else if (sLL && AO){
            shooter.setDistanceTarget(simpleLimeLight.botX(), simpleLimeLight.botY(), goalX, goalY, shooterOn);

            simpleLimeLight.Update();

            if (blueAlliance) {
                simpleLimeLight.BlueAlliance();
            } else {
                simpleLimeLight.RedAlliance();
            }
        }
        shooter.update();

        //
        if (TT) {
            turret.OdomTrack(pinpoint.GetXPos(), pinpoint.GetYPos(), pinpoint.heading(), goalX, goalY);

            turret.Rotate();
        }

//        if (gLL && (llTracking.column == 1 || llTracking.column == 3)) {
//            hood.MaxPos();
//        } else {
//            hood.LowestPos();
//        }

//        if (!shooterOn) {
//            mechDrive.drive(gamepad1);
//        } else {
//            orientate.Rotate(blueAlliance);
//        }

        //Auto Rotate
        if (shooterOn && gLL && AO) {
            if (llTracking.targetVisible) {
                orientate.GridRotate(blueAlliance);
                aligned = orientate.GridTeleopAligned();
            } else {
//                aligned = orientate.OdomRotate(blueAlliance);
            }
        } else if (shooterOn && sLL & AO) {
            if (simpleLimeLight.targetVisible) {
                orientate.SimpleRotate(blueAlliance);
                aligned = orientate.SimpleTeleopAligned();
            } else {
//                aligned = orientate.OdomRotate(blueAlliance);
            }
        }

        //Circle for shooting sequence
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

        //Gate Opening
        if (shooterOn && !gateOpened && shooter.currentVelo >= shooter.rpmThreshold) {
            gate.GateOpen();
            revTimer.reset();
            shooterIntakePending = true;
            gateOpened = true;
        }

        //Intake for shooter
        if (shooterOn && aligned && shooterIntakePending && revTimer.milliseconds() >= 500.0) {
            intake.StartIntake();
            shooterIntakePending = false;
        }

        //Right Bumper for Intake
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

        //Left Bumper for Outtake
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

        //Dpad up for alliance switch
        if (gamepad1.dpad_up && !DBU) {
            blueAlliance = !blueAlliance;
            redAlliance = !blueAlliance;
        }
        DBU = gamepad1.dpad_up;

        //Left Trigger for vision switch
        if (gamepad1.left_trigger_pressed && !LTP) {
            gLL = !gLL;
            sLL = !gLL;
        }
        LTP = gamepad1.left_trigger_pressed;

        //Right Trigger for Aiming Switch
        if (gamepad1.right_trigger_pressed && !RTP) {
            TT = !TT;
            AO = !TT;
            if (!TT) turret.Stop();
        }
        RTP = gamepad1.right_trigger_pressed;

        //Dpad down for reZero
        if (gamepad1.dpad_down && blueAlliance) {
            pinpoint.setPos(138.659124016, 2.080380315, 0);
        }
        if (gamepad1.dpad_down && !blueAlliance) {
            pinpoint.setPos(141.919619685, 5.340875984, 270);
        }

        //Square for Ramp sequence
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


//        if (gamepad1.right_trigger > 0.5) {
//            turret.SetTargetAngle(180);
//        }
//
//        if (gamepad1.left_trigger > 0.5) {
//            turret.SetTargetAngle(360);
//        }
//
//        if (gamepad1.dpad_right) {
//            turret.SetTargetAngle(0);
//        }
//
//        turret.Rotate();

//        intakeFull = breakBeam.isBeam1Broken() && breakBeam.isBeam2Broken() && breakBeam.isBeam3Broken() && breakBeam.isBeam4Broken();
//        aligned = simpleLimeLight.targetVisible && Math.abs(simpleLimeLight.tx) <= AutonAutoOrientate.tolerance;

//        if (breakBeam.IntakeFull() && !shooterOn && !outtakeOn) {
//            intake.StopIntake();
//            intakeOn = false;
//        }
//
//        if (orientate.TeleopAligned() && breakBeam.IntakeFull()) {
//            rgb.IndicatorGREEN();
//        } else if (simpleLimeLight.targetVisible) {
//            rgb.IndicatorYELLOW();
//        } else if (breakBeam.IntakeFull()) {
//            rgb.IndicatorBLUE();
//        } else {
//            rgb.IndicatorRED();
//        }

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

        telemetry.addData("Vision Mode", gLL ? "trackingLL" : "simpleLL");
        telemetry.addData("Alliance:", blueAlliance ? "Blue" : "Red");
        if (TT) {
            telemetry.addData("Turret Mode: ", "true");
        } else if (AO) {
            telemetry.addData("Orientate Mode: ", "true");
        }
        telemetry.addData("Shooter Target Velocity", shooter.sConfig.targetVelo);
        telemetry.addData("Shooter Velocity", shooter.currentVelo);
        telemetry.addData("Velocity Threshold", shooter.rpmThreshold);

        telemetry.addData("Teleop Pinpoint X (Inch)", pinpoint.GetXPos());
        telemetry.addData("Teleop Pinpoint Y (Inch)", pinpoint.GetYPos());
        telemetry.addData("Teleop Pinpoint heading (deg)", pinpoint.heading());

        if (AO) {
            if (gLL) {

                telemetry.addData("Selected Tag", llTracking.targetID);
                telemetry.addData("Target Visible", llTracking.targetVisible);
                telemetry.addData("Target X Displacement: ", llTracking.tx);

                telemetry.addData("column", llTracking.column);
                telemetry.addData("row", llTracking.row);

            } else {

                telemetry.addData("Selected Tag", blueAlliance ? simpleLimeLight.blueID : simpleLimeLight.redID);
                telemetry.addData("Target Visible", simpleLimeLight.targetVisible);
                telemetry.addData("Target X Displacement: ", simpleLimeLight.tx);

            }
        } else {
            if (gLL) {

                telemetry.addData("Selected Tag", llTracking.targetID);
                telemetry.addData("Target Visible", llTracking.targetVisible);
                telemetry.addData("Target X Displacement: ", llTracking.tx);

                telemetry.addData("column", llTracking.column);
                telemetry.addData("row", llTracking.row);
            } else {

                telemetry.addData("Selected Tag", blueAlliance ? simpleLimeLight.blueID : simpleLimeLight.redID);
                telemetry.addData("Target Visible", simpleLimeLight.targetVisible);
                telemetry.addData("Target X Displacement: ", simpleLimeLight.tx);
            }

            telemetry.addData("Turret Ticks: ", turret.TurretTicks());
            telemetry.addData("Current Angle", turret.currentAngle);
            telemetry.addData("Target Angle", turret.targetAngle);
            telemetry.addData("Error", turret.error);
            telemetry.addData("Motor Power", turret.motorPower);
            telemetry.addData("Turret speed (ticks/s)", turret.turretMotor.getVelocity());
        }

        telemetry.addData("goalX: ", goalX);
        telemetry.addData("goalY: ", goalY);
//        telemetry.addData("Displacement: ", );
        telemetry.addData("min dist from hive", simpleLimeLight.MinDist());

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