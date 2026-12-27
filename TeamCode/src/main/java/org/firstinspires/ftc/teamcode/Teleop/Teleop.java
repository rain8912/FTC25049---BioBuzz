package org.firstinspires.ftc.teamcode.Teleop;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Sensor.OdometryWheels;
import org.firstinspires.ftc.teamcode.Sensor.RGBIndicator;
import org.firstinspires.ftc.teamcode.Sensor.RobotGeometry;
import org.firstinspires.ftc.teamcode.Servo.FlowerRamp;
import org.firstinspires.ftc.teamcode.Servo.TransferGate;
import org.firstinspires.ftc.teamcode.Teleop.Subsystems.AutoOrientate;
import org.firstinspires.ftc.teamcode.Teleop.Subsystems.Intake;
import org.firstinspires.ftc.teamcode.Teleop.Subsystems.MechDrive;
import org.firstinspires.ftc.teamcode.Teleop.Subsystems.Shooter;
import org.firstinspires.ftc.teamcode.Testing.Subsystems.TurretTesting;
import org.firstinspires.ftc.teamcode.Vision.LimeLightTracking;
import org.firstinspires.ftc.teamcode.Vision.OdometryHiveTracking;
import org.firstinspires.ftc.teamcode.Vision.SimpleLimeLight;

/**
 * Stationary shots. Before INIT put the turret at its 142.93 degree mark with
 * the cable at its reference winding. The constructor resets the encoder.
 * Right trigger switches aiming modes. Circle toggles the shot request.
 * Stop driving before requesting a shot.
 */
@Config
@TeleOp(name = "Teleop")
public class Teleop extends OpMode {
    private static final String BUILD_LABEL = "Chassis center / turret pivot";
    private static final double GATE_TO_INTAKE_MS = 500.0;

    private Shooter shooter;
    private MechDrive mechDrive;
    private Intake intake;
    private TransferGate gate;
    private FlowerRamp flowerRamp;
    private LimeLightTracking llTracking;
    private SimpleLimeLight simpleLimeLight;
    private AutoOrientate orientate;
    private OdometryWheels pinpoint;
    private TurretTesting turret;
    private RGBIndicator rgb;

    private boolean blueAlliance = true;
    private boolean gridVision = true;
    private boolean turretMode = false;
    private boolean returningHome = false;
    private boolean startPosePending, previousPoseReset, previousAlliance;
    private boolean previousCircle, previousRB, previousLB, previousSquare;
    private boolean previousLeftTrigger, previousRightTrigger;
    private boolean shooterOn, rampDown, aligned;
    private final OdometryHiveTracking aim = new OdometryHiveTracking();

    // Circle arms one automatic start. A manual intake command cancels
    // that pending start for the rest of the shot, even before the gate opens.
    private boolean gateOpened, shooterIntakePending;
    private final ElapsedTime revTimer = new ElapsedTime();
    private enum IntakeCommand { STOPPED, INTAKE, OUTTAKE }
    private IntakeCommand intakeCommand = IntakeCommand.STOPPED;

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
        orientate.stopMotors();
        shooter.stopShooter();
        commandIntake(IntakeCommand.STOPPED);
        pinpoint = new OdometryWheels(hardwareMap);

        rgb = new RGBIndicator();
        // A configuration without the turret can still run the team's chassis TeleOp.
        if (hardwareMap.tryGet(DcMotorEx.class, "turretMotor") != null) {
            turret = new TurretTesting(hardwareMap);
        }
    }

    @Override
    public void init_loop() {
        telemetry.addData("TeleOp build", BUILD_LABEL);
        updateAllianceSelection();
        pinpoint.Update();
        telemetry.addData("Alliance", blueAlliance ? "Blue" : "Red");
        telemetry.addData("Start center X, Y (in)", "%.2f, %.2f",
                RobotGeometry.startX(blueAlliance), RobotGeometry.startY(blueAlliance));
        telemetry.addData("Starting heading (deg)", RobotGeometry.startHeading(blueAlliance));
        telemetry.addData("Pinpoint status", pinpoint.getDeviceStatus());
        telemetry.addLine("D-pad up: select alliance. Keep still; starting pose is applied after START and READY.");

        if (turret == null) {
            telemetry.addLine("turretMotor unavailable. Chassis aiming only.");
        } else {
            turret.Update();
            telemetry.addData("Turret ticks", turret.encoderTicks);
            telemetry.addData("Turret angle (deg)", turret.currentAngle);
            telemetry.addLine("Check the 142.93 degree mark. Re-INIT if repositioned.");
        }
        telemetry.update();
    }

    @Override
    public void start() {
        startPosePending = true;
        previousPoseReset = gamepad1.dpad_down;
    }

    @Override
    public void loop() {
        telemetry.addData("TeleOp build", BUILD_LABEL);
        updateAllianceSelection();
        pinpoint.Update();
        boolean poseResetPressed = gamepad1.dpad_down && !previousPoseReset;
        previousPoseReset = gamepad1.dpad_down;
        if (startPosePending) {
            if (!pinpoint.isReady()) {
                telemetry.addData("Pinpoint status", pinpoint.getDeviceStatus());
                telemetry.addLine("Waiting for READY. Keep robot still.");
                telemetry.update();
                return;
            }
            resetAlliancePose();
            gate.GateClose();
            shooter.standbyShooter();
            flowerRamp.OpenPos();
            startPosePending = false;
        } else if (poseResetPressed) {
            resetAlliancePose();

            if (turret != null) {
                turretMode = false;
                resetShotControls();
                returningHome = true;
            }
        }

        // Select the owner of this loop before either mode can command a shot.
        boolean switched = gamepad1.right_trigger_pressed && !previousRightTrigger && turret != null;
        previousRightTrigger = gamepad1.right_trigger_pressed;
        if (returningHome) {
            mechDrive.drive(gamepad1);
            turret.returnToStart();
            previousCircle = gamepad1.circle;

            if (turret.isAligned()) {
                turret.Stop();
                returningHome = false;
            }

            telemetry.addLine("Returning turret home");
            telemetry.addData("Current Angle", turret.currentAngle);
            telemetry.addData("Target Angle", turret.targetAngle);
            telemetry.update();
            return;
        }
        if (switched) switchAimMode();

        mechDrive.drive(gamepad1);
        aim.update(pinpoint.botX(), pinpoint.botY(), pinpoint.heading(), blueAlliance);
        if (!pinpoint.isReady() || !aim.isValid()) {
            if (turret != null) turret.Stop();
            if (shooterOn || gateOpened) resetShotControls();
            shooter.stopShooter();
            previousCircle = gamepad1.circle;
            // Keep manual intake controls responsive even if localization drops out.
            updateIntakeControls();
            updateVisionSwitch();
            telemetry.addData("Aiming paused", "Check Pinpoint and range (%s)", pinpoint.getDeviceStatus());
            telemetry.update();
            return;
        }
        runDriverControls();
        telemetry.addData("Chassis X, Y (in)", "%.2f, %.2f", pinpoint.botX(), pinpoint.botY());
        telemetry.addData("Heading (deg)", "%.2f", pinpoint.heading());
        telemetry.addData("Pivot X, Y (in)", "%.2f, %.2f", aim.pivotX, aim.pivotY);
        telemetry.addData("HIVE X, Y (in)", "%.2f, %.2f", aim.goalX, aim.goalY);
        telemetry.addData("Pivot to HIVE (in)", "%.2f", aim.distance);
        telemetry.addData("Intake command", intakeCommand);
        telemetry.addData("Auto feed pending", shooterIntakePending);
        telemetry.addData("Shot status", shotStatus());
        if (turretMode) {
            showTurretTelemetry();
        } else {
            showChassisTelemetry();
        }
        telemetry.update();
    }

    private void switchAimMode() {
        turret.Stop();
        if (shooterOn || gateOpened) resetShotControls();
        aligned = false;
        previousCircle = gamepad1.circle;
        turretMode = !turretMode;
    }

    private void resetShotControls() {
        shooterOn = gateOpened = shooterIntakePending = aligned = false;
        gate.GateClose();
        commandIntake(IntakeCommand.STOPPED);
        shooter.standbyShooter();
    }

    // Keep the chassis control order for both aiming modes.
    private void runDriverControls() {
        if (gridVision) {
            llTracking.Update(blueAlliance, pinpoint.botX(), pinpoint.botY());
        } else {
            simpleLimeLight.Update(blueAlliance, pinpoint.botY());
        }
        shooter.setDistanceTarget(aim.distance);
        shooter.update();

        boolean circle = gamepad1.circle;
        if (circle && !previousCircle) {
            shooterOn = !shooterOn;
            if (shooterOn) {
                shooter.startShooter();
                gateOpened = false;
                shooterIntakePending = true;
            } else {
                shooter.standbyShooter();
                gate.GateClose();
                gateOpened = false;
                shooterIntakePending = false;
                commandIntake(IntakeCommand.STOPPED);
            }
        }
        previousCircle = circle;

        updateAim();

        // Original gate opens at the lower RPM threshold. Alignment gates the intake.
        if (shooterOn && !gateOpened && shooter.currentVelo >= shooter.rpmThreshold) {
            gate.GateOpen();
            revTimer.reset();
            gateOpened = true;
        }
        updateIntakeControls();
        updateVisionSwitch();
    }

    // Both modes use the last motor command as the toggle state. Driver
    // input takes priority, including on the loop when the feed delay expires.
    private void updateIntakeControls() {
        boolean rb = gamepad1.right_bumper;
        boolean lb = gamepad1.left_bumper;
        boolean square = gamepad1.square;
        boolean collect = rb && !previousRB;
        boolean reverse = lb && !previousLB;
        boolean ramp = square && !previousSquare;
        previousRB = rb;
        previousLB = lb;
        previousSquare = square;

        if (collect || reverse || ramp) {
            shooterIntakePending = false;
            if (ramp) {
                rampDown = !rampDown;
                if (rampDown) flowerRamp.DownPos();
                else flowerRamp.OpenPos();
                commandIntake(rampDown ? IntakeCommand.INTAKE : IntakeCommand.STOPPED);
            } else {
                IntakeCommand requested = reverse ? IntakeCommand.OUTTAKE : IntakeCommand.INTAKE;
                commandIntake(intakeCommand == requested ? IntakeCommand.STOPPED : requested);
            }
            return;
        }

        if (shooterOn && gateOpened && shooterIntakePending && aligned
                && revTimer.milliseconds() >= GATE_TO_INTAKE_MS) {
            commandIntake(IntakeCommand.INTAKE);
            shooterIntakePending = false;
        }
    }

    private void commandIntake(IntakeCommand command) {
        intakeCommand = command;
        switch (command) {
            case INTAKE:
                intake.StartIntake();
                break;
            case OUTTAKE:
                intake.StartOuttake();
                break;
            case STOPPED:
                intake.StopIntake();
                break;
        }
    }

    // Only the aiming mechanism changes. The result starts automatic feed
    // once. It does not cancel the shot or stop an intake that is running.
    private void updateAim() {
        aligned = false;
        // Turret tracking stays active between shots. Chassis aiming starts on Circle.
        if (!turretMode && !shooterOn) return;
        if (turretMode) {
            turret.OdomTrack(aim);
            aligned = turret.isAligned();
        } else if (gridVision && llTracking.targetSeen) {
            orientate.GridRotate(blueAlliance);
            aligned = orientate.GridTeleopAligned();
        } else if (!gridVision && simpleLimeLight.targetSeen) {
            orientate.SimpleRotate(blueAlliance);
            aligned = orientate.SimpleTeleopAligned();
        } else {
            // Limelight measures camera error directly. Only odometry needs the
            // shooter's angle relative to the chassis (zero for a fixed forward shooter).
            if (turret != null) turret.Update();
            double error = aim.chassisError(turret == null ? 0.0 : turret.currentAngle);
            aligned = orientate.OdomRotate(error);
            telemetry.addData("Chassis aim error (deg)", "%.2f", error);
        }
    }

    private void updateVisionSwitch() {
        if (gamepad1.left_trigger_pressed && !previousLeftTrigger) {
            gridVision = !gridVision;
        }
        previousLeftTrigger = gamepad1.left_trigger_pressed;
    }

    private void showChassisTelemetry() {
        telemetry.addData("Vision Mode", gridVision ? "trackingLL" : "simpleLL");
        telemetry.addData("Alliance:", blueAlliance ? "Blue" : "Red");
        telemetry.addData("Orientate Mode: ", "true");
        telemetry.addData("Shooter Target Velocity", Shooter.sConfig.targetVelo);
        telemetry.addData("Shooter Velocity", shooter.currentVelo);
        telemetry.addData("Velocity Threshold", shooter.rpmThreshold);
        telemetry.addLine("At heading 0: forward +X, right -Y. At 180: forward -X, right +Y.");
        telemetry.addLine("D-pad up: alliance | D-pad down: reset pose once while at the starting position");

        if (gridVision) {
            telemetry.addData("Target Visible", llTracking.targetVisible);
            telemetry.addData("Selected Tag", llTracking.targetID);
            telemetry.addData("Target X Displacement: ", llTracking.tx);
            telemetry.addData("Latching tx: ", llTracking.lastSeenTx);
            telemetry.addData("column", llTracking.column);
            telemetry.addData("row", llTracking.row);
        } else {
            telemetry.addData("Target Visible", simpleLimeLight.targetVisible);
            telemetry.addData("Selected Tag", blueAlliance
                    ? simpleLimeLight.BlueTagSelector(pinpoint.botY())
                    : simpleLimeLight.RedTagSelector(pinpoint.botY()));
            telemetry.addData("Target X Displacement: ", simpleLimeLight.tx);
        }
    }

    private void updateAllianceSelection() {
        if (gamepad1.dpad_up && !previousAlliance) {
            blueAlliance = !blueAlliance;
        }
        previousAlliance = gamepad1.dpad_up;
    }

    private void resetAlliancePose() {
        pinpoint.setAllianceStart(blueAlliance);
        pinpoint.Update();
        aligned = false;
        shooterIntakePending = false;
    }

    private String shotStatus() {
        if (!shooterOn) return "Standby";
        if (!gateOpened) return "Waiting for RPM threshold";
        if (shooterIntakePending) {
            if (!aligned) return "Waiting for alignment";
            return "Gate open, waiting to feed";
        }
        return intakeCommand == IntakeCommand.INTAKE ? "Feeding" : "Gate open, manual control";
    }

    private void showTurretTelemetry() {
        telemetry.addData("Alliance", blueAlliance ? "Blue" : "Red");
        telemetry.addData("Turret Mode: ", "true");
        telemetry.addData("Pinpoint status", pinpoint.getDeviceStatus());
        telemetry.addData("Turret ticks", turret.encoderTicks);
        telemetry.addData("Turret angle (deg)", "%.2f", turret.currentAngle);
        telemetry.addData("HIVE field angle (deg)", "%.2f", turret.hiveFieldAngle);
        telemetry.addData("HIVE from front (deg)", "%.2f", turret.hiveAngleFromRobotFront);
        telemetry.addData("Turret target (deg)", "%.2f", turret.targetAngle);
        telemetry.addData("Turret error (deg)", "%.2f", turret.error);
        telemetry.addData("Turret power", "%.3f", turret.motorPower);
        telemetry.addData("Turret speed (ticks/s)", "%.1f", turret.turretMotor.getVelocity());
        telemetry.addData("Reachable target", Double.isFinite(turret.targetAngle));
        telemetry.addData("Aligned", aligned);
        telemetry.addData("RPM actual / target", "%.0f / %.0f", shooter.currentVelo, Shooter.sConfig.targetVelo);
        telemetry.addData("RPM ready", shooter.currentVelo >= shooter.rpmThreshold);
        telemetry.addData("Shot requested", shooterOn);
        telemetry.addData("Gate open", gateOpened);
        telemetry.addData("Feeding", gateOpened && intakeCommand == IntakeCommand.INTAKE);
    }

    @Override
    public void stop() {
        if (turret != null) turret.Stop();
        if (gate != null) gate.GateClose();
        if (intake != null) commandIntake(IntakeCommand.STOPPED);
        if (shooter != null) shooter.stopShooter();
        if (orientate != null) orientate.stopMotors();
    }
}
