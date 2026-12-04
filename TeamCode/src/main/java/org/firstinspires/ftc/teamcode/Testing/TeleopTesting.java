package org.firstinspires.ftc.teamcode.Testing;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

//import org.firstinspires.ftc.teamcode.Sensor.IntakeSensorDetector;
//import org.firstinspires.ftc.teamcode.Sensor.BreakBeam;
import org.firstinspires.ftc.teamcode.Servo.TransferGate;
import org.firstinspires.ftc.teamcode.Teleop.Subsystems.Intake;
import org.firstinspires.ftc.teamcode.Teleop.Subsystems.MechDrive;
import org.firstinspires.ftc.teamcode.Testing.Subsystems.ShooterTesting;
import org.firstinspires.ftc.teamcode.Testing.Subsystems.AutoOrientationTesting;
import org.firstinspires.ftc.teamcode.Testing.Subsystems.OdometryTesting;
import org.firstinspires.ftc.teamcode.Testing.Subsystems.ShooterTuning;

@Config
@TeleOp(name="Testing")
public class TeleopTesting extends OpMode {
    public static double fieldMinXmm = 0.0;
    public static double fieldMaxXmm = 0.0;
    public static double fieldMinYmm = 0.0;
    public static double fieldMaxYmm = 0.0;

    private ShooterTesting shooter;
    private boolean circle, RB, LB, bCross = false;
    private boolean shooterOn, intakeOn, outtakeOn, transfer = false;
    private boolean gateOpened = true;
    private MechDrive mechDrive;
    private Intake intake;
    private TransferGate gate;
    private OdometryTesting odometry;
    private ShooterTuning shooterTuning;
    private AutoOrientationTesting autoOrientation;
    //    private BreakBeam breakBeam;
//    private LimeLight limeLight;
//    private IntakeSensorDetector colourSensor;
    private final ElapsedTime revTimer = new ElapsedTime();

    @Override
    public void init() {
        shooter = new ShooterTesting(hardwareMap);
        mechDrive = new MechDrive(hardwareMap);
        intake = new Intake(hardwareMap);
        gate = new TransferGate(hardwareMap);
        odometry = new OdometryTesting(hardwareMap);
        shooterTuning = new ShooterTuning(hardwareMap);
        autoOrientation = new AutoOrientationTesting(
                hardwareMap,
                mechDrive,
                odometry,
                fieldMinXmm,
                fieldMaxXmm,
                fieldMinYmm,
                fieldMaxYmm
        );
//        breakBeam = new BreakBeam(hardwareMap);
//        colourSensor = new IntakeSensorDetector(hardwareMap);
//        limeLight = new LimeLight(hardwareMap);
//        limeLight.pipelineSwitch(1);
    }

//    public void start() {
//        gate.GateClose();
//    }

    public void loop() {

        boolean aligningBlue = gamepad1.dpad_up;
        boolean aligningRed = gamepad1.dpad_down;
        if (aligningBlue ^ aligningRed) {
            autoOrientation.setFieldBounds(
                    fieldMinXmm,
                    fieldMaxXmm,
                    fieldMinYmm,
                    fieldMaxYmm
            );
            boolean targetVisible = autoOrientation.Orientate(aligningBlue);
            telemetry.addData("Auto align alliance", aligningBlue ? "Blue" : "Red");
            telemetry.addData("Auto align bounds configured", autoOrientation.isFieldBoundsConfigured());
            telemetry.addData("Auto align target visible", targetVisible);
            telemetry.addData("Auto align target ID", autoOrientation.getTargetId());
            telemetry.addData("Auto align tx (deg)", autoOrientation.getTurnErrorDegrees());
            telemetry.addData("Auto align turn power", autoOrientation.getTurnPower());
            telemetry.addData("Auto align centered", autoOrientation.isAligned());
        } else {
            autoOrientation.stopRotation();
            mechDrive.drive(gamepad1);
        }

        shooterTuning.update();

        if(gamepad1.circle && !circle) {
            shooterOn = !shooterOn;
            circle = true;

            if (shooterOn) {
                shooter.startShoot();
                revTimer.reset();
                gateOpened = false;
            } else {
                shooter.stopShoot();
            }
        }
        circle = gamepad1.circle;

        if (shooterOn && !gateOpened && revTimer.milliseconds() >= 2000) {
            gate.GateOpen();
            gateOpened = true;
        }

//        if (breakBeam.isBeam4Broken() && breakBeam.isBeam3Broken() && breakBeam.isBeam2Broken() && breakBeam.isBeam1Broken()) {
//            intakeOn = false;
//        }

        if(gamepad1.right_bumper && !RB) {
            intakeOn = !intakeOn;
            RB = true;

            if(intakeOn) {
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

        odometry.Update();

        telemetry.addData("odometry x", odometry.getX());
        telemetry.addData("odometry y", odometry.getY());
        telemetry.addData("heading", odometry.getHeading());

        telemetry.addData("currentVelo", shooterTuning.currentVelo);
        telemetry.addData("targetVelo", shooterTuning.sConfig.targetVelo);
        telemetry.addData("Kf", shooterTuning.sConfig.kF);
        telemetry.addData("Ks", shooterTuning.sConfig.kS);
        telemetry.addData("Kd", shooterTuning.sConfig.kD);
        telemetry.addData("Kp", shooterTuning.sConfig.kP);

        telemetry.update();
    }

    @Override
    public void stop() {
        autoOrientation.stop();
    }
}