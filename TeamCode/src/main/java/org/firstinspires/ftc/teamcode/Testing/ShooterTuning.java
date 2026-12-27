package org.firstinspires.ftc.teamcode.Testing;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.arcrobotics.ftclib.controller.PIDController;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.internal.system.AppUtil;
import org.firstinspires.ftc.teamcode.Sensor.OdometryWheels;
import org.firstinspires.ftc.teamcode.Servo.TransferGate;
import org.firstinspires.ftc.teamcode.Teleop.Subsystems.Intake;
import org.firstinspires.ftc.teamcode.Teleop.Subsystems.Shooter;
import org.firstinspires.ftc.teamcode.Testing.Subsystems.TurretTesting;
import org.firstinspires.ftc.teamcode.Vision.OdometryHiveTracking;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Locale;

/**
 * Stationary practice only. Mark turret home (142.93 deg, neutral cable winding)
 * BEFORE INIT. Empty the robot for all dry tests. No drivetrain commands.
 *
 * Gamepad 1: triangle changes tests while stopped. Hold RT to run, release to
 * stop. Circle stops all motors. D-pad up/down selects, left/right fine-tunes,
 * left stick Y repeats. Cross loads a good fit locally in MANUAL while off.
 * AUTO_PID: empty wheel only. Hold RT for the full comparison. Cross while
 * stopped toggles a validated candidate and the original session settings.
 * SHOTS: LT alone moves the turret. With RT held, Square toggles the gate,
 * RB/LB run intake/reverse while held. Cross marks a hit, R3 marks a miss.
 * L3 while stopped at the alliance start sets Pinpoint's field coordinates.
 *
 * Uses the team's local active TurretTesting and Shooter classes. Reads the
 * current gains once. No writes to Shooter.sConfig, rpmLUT or turret gains.
 */
@TeleOp(name = "ShooterTuning", group = "Testing")
public class ShooterTuning extends OpMode {
    // Bench defaults, NOT mechanical ratings. Verify before enabling hardware.
    private static final int[] LEVELS = {3000, 3200, 3400, 3600, 3800};
    private static final double MAX_TARGET = 3800, RPM_TRIP = 4200, POWER_LIMIT = 0.90;
    private static final double REFERENCE_VOLTS = 12.5, BAND = 50;
    private static final boolean ENABLE_HOOD = false;
    private static final double HOOD_MIN = 0.0, HOOD_MAX = 0.4; // verify linkage first
    private static final double TURRET_HOME = TurretTesting.START_ANGLE;

    private enum Test { MANUAL, SWEEP, SHOTS, AUTO_PID }
    private enum Field { RPM, PID, FF, kF, kS, kP, kI, kD, Compare, Aim, Angle, Hood }
    private Test test = Test.MANUAL;
    private int selection;
    private DcMotorEx wheel;
    private VoltageSensor battery;
    private Intake intake;
    private Servo gate, hood;
    private OdometryWheels pinpoint;
    private final OdometryHiveTracking aim = new OdometryHiveTracking();
    private TurretTesting turret;
    private final PIDController controller = new PIDController(0, 0, 0);
    private double kp, ki, kd, kf, ks, ticksPerRev;
    private boolean usePid = true, useFF = true;
    private double manualRPM = 3450, manualAngle = TURRET_HOME, hoodPos = Double.NaN;
    private boolean hiveAim, blue = true, referenced, poseOK, aiming, running, gateOpen;
    private double x, y, heading, gx, gy, distance, aimTarget, aimError;
    private double target, rpm, volts, power, feedback, ff;
    private int intakeDir, hits, misses;
    private boolean locked = true;
    private String status = "Release triggers and bumpers", event = "";
    private long epoch, now, lastLoop, nextScreen, nextLog, nextRepeat;
    private long runStart, aimStart, lastMotion, gateStart, stepStart;
    private double motionAngle;
    private int prevKeys, pressed;
    private static final int UP=1, DOWN=2, LEFT=4, RIGHT=8, TRI=16,
            SQUARE=32, CROSS=64, L3=128, R3=256;
    private int level;
    private boolean stepPending;
    private final double[] measured = new double[LEVELS.length];
    private final double[] drive = new double[LEVELS.length];
    private final Stats stats = new Stats();
    private double fitF = Double.NaN, fitS = Double.NaN, r2 = Double.NaN;
    private BufferedWriter log;
    private String fileName = "Logging off";

    @Override public void init() {
        wheel = hardwareMap.get(DcMotorEx.class, "shooterMotor");
        wheel.setPower(0);
        wheel.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        wheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        battery = hardwareMap.voltageSensor.iterator().next();
        ticksPerRev = Shooter.TICKS_PER_REV;
        kp = Shooter.sConfig.kP;
        ki = Shooter.sConfig.kI;
        kd = Shooter.sConfig.kD;
        kf = Shooter.sConfig.kF;
        ks = Shooter.sConfig.kS;
        if (hardwareMap.tryGet(DcMotorEx.class, "frontIntake") != null &&
                hardwareMap.tryGet(DcMotorEx.class, "backIntake") != null) {
            intake = new Intake(hardwareMap);
            intake.StopIntake();
        }
        // Use the same servo direction and positions as TransferGate. Do not
        // call Servo.close(), which is a device lifecycle operation.
        gate = hardwareMap.tryGet(Servo.class, "gate");
        if (gate != null) {
            gate.setDirection(Servo.Direction.REVERSE);
            setGate(false);
        }
        if (ENABLE_HOOD) hood = hardwareMap.tryGet(Servo.class, "hood");
        if (hardwareMap.tryGet(DcMotorEx.class, "turretMotor") != null)
            turret = new TurretTesting(hardwareMap);
        if (hardwareMap.tryGet(GoBildaPinpointDriver.class, "pinpoint") != null)
            pinpoint = new OdometryWheels(hardwareMap);
        openLog();
    }

    private int buttons() {
        return (gamepad1.dpad_up ? UP : 0) | (gamepad1.dpad_down ? DOWN : 0)
                | (gamepad1.dpad_left ? LEFT : 0) | (gamepad1.dpad_right ? RIGHT : 0)
                | (gamepad1.triangle ? TRI : 0) | (gamepad1.square ? SQUARE : 0)
                | (gamepad1.cross ? CROSS : 0) | (gamepad1.left_stick_button ? L3 : 0)
                | (gamepad1.right_stick_button ? R3 : 0);
    }
    private boolean tapped(int key) { return (pressed & key) != 0; }

    @Override public void init_loop() {
        int keys = buttons();
        if ((keys & ~prevKeys & UP) != 0) blue = !blue;
        prevKeys = keys;
        if (pinpoint != null) pinpoint.Update();
        telemetry.addData("D-pad up changes alliance", blue ? "BLUE" : "RED");
        telemetry.addData("Pinpoint", pinpoint == null ? "absent" : pinpoint.getDeviceStatus());
        telemetry.addData("Turret", turret == null ? "absent" : "Check 142.93 deg and winding");
        telemetry.addData("Gate / intake / hood enabled", "%b / %b / %b",
                gate != null, intake != null, hood != null);
        telemetry.addData("CSV", fileName);
        telemetry.addLine("Empty robot for all dry tests. Release all controls.");
        telemetry.addLine("After START press L3 at the alliance start for field X/Y.");
        telemetry.update();
    }

    @Override public void start() {
        epoch = System.nanoTime();
        prevKeys = buttons();
    }

    @Override public void loop() {
        now = (System.nanoTime() - epoch) / 1000000L;
        int keys = buttons();
        pressed = keys & ~prevKeys;
        prevKeys = keys;
        event = "";
        boolean rt = gamepad1.right_trigger > 0.55;
        boolean lt = gamepad1.left_trigger > 0.55;
        boolean neutral = gamepad1.right_trigger < 0.15 && gamepad1.left_trigger < 0.15
                && !gamepad1.right_bumper && !gamepad1.left_bumper && !gamepad1.square;
        if (gamepad1.circle) halt("Circle stop");
        else if ((running || aiming) && now - lastLoop > 300) halt("Loop delay");
        else if ((running && !rt) || (aiming && !lt)) halt("Released");
        lastLoop = now;
        volts = battery.getVoltage();
        rpm = wheel.getVelocity() * 60.0 / ticksPerRev;
        readPose();
        if (turret != null) turret.Update();
        updateAimTarget();

        if (!gamepad1.circle && locked && neutral) locked = false;
        if (!locked) {
            if (rt && lt) halt("Use one trigger at a time");
            else if (lt) moveTurret();
            else if (rt) {
                if (!running) beginRun();
                if (running) runWheel();
            } else if (neutral) {
                if (status.equals("Release triggers and bumpers")) status = "Ready";
                if (tapped(TRI)) {
                    test = Test.values()[(test.ordinal()+1) % Test.values().length];
                    selection = 0;
                    status = automatic() ? "EMPTY robot before RT" : "Ready";
                    mark("MODE");
                } else if (tapped(L3)) setReference();
                else if (test == Test.MANUAL && tapped(CROSS)) loadFit();
                else if (test == Test.AUTO_PID && tapped(CROSS)) auto.toggle();
                else if (!automatic()) edit();
            }
        }
        if (test == Test.SHOTS && !gamepad1.circle && !aiming && !locked) {
            if (tapped(CROSS)) { hits++; mark("HIT"); }
            else if (tapped(R3)) { misses++; mark("MISS"); }
        }
        if (now >= nextLog || !event.isEmpty()) {
            writeRow();
            nextLog = now + 40;
        }
        if (now >= nextScreen) {
            display();
            nextScreen = now + 100;
        }
    }

    private void readPose() {
        poseOK = false;
        x = y = heading = distance = gx = gy = Double.NaN;
        if (pinpoint == null) return;
        pinpoint.Update();
        if (!pinpoint.isReady()) return;
        x = pinpoint.botX();
        y = pinpoint.botY();
        heading = pinpoint.heading();
        if (!referenced || !Double.isFinite(x) || !Double.isFinite(y)
                || !Double.isFinite(heading)) return;
        aim.update(x, y, heading, blue);
        gx = aim.goalX;
        gy = aim.goalY;
        distance = aim.distance;
        poseOK = aim.isValid();
    }

    private void setReference() {
        if (pinpoint == null || !pinpoint.isReady()) {
            status = "Pinpoint not ready";
            return;
        }
        pinpoint.setAllianceStart(blue);
        referenced = true;
        readPose();
        updateAimTarget();
        status = "Field pose set";
        mark("POSE_RESET");
    }

    private void updateAimTarget() {
        aimTarget = aimError = Double.NaN;
        if (turret == null) return;
        if (hiveAim && !poseOK) return;
        double wanted = hiveAim ? aim.turretBearing : manualAngle;
        turret.SetTargetAngle(wanted);
        aimTarget = turret.targetAngle;
        aimError = aimTarget - turret.currentAngle;
    }

    private void moveTurret() {
        if (!Double.isFinite(rpm) || Math.abs(rpm) > 100) {
            halt("Wait for wheel to stop");
            return;
        }
        if (test != Test.SHOTS || turret == null || !Double.isFinite(aimError)) {
            halt("Need SHOTS and valid aim");
            return;
        }
        if (!aiming) {
            aiming = true;
            aimStart = lastMotion = now;
            motionAngle = turret.currentAngle;
            mark("AIM");
        }
        if (Math.abs(turret.currentAngle - motionAngle) >= 0.8) {
            if (Math.abs(aimError) > 4 &&
                    (turret.currentAngle-motionAngle)*aimError < 0) {
                halt("Check turret direction");
                return;
            }
            lastMotion = now;
            motionAngle = turret.currentAngle;
        }
        if (turret.isAligned()) { halt("Aligned"); return; }
        if (now - lastMotion > 450 || now - aimStart > 4000 || Math.abs(aimError) > 180.01) {
            halt("Check turret travel / encoder");
            return;
        }
        status = "Aiming - release LT to stop";
        turret.Rotate();
    }

    private Field selected() { return Field.values()[selection]; }
    private void edit() {
        int n = test == Test.MANUAL ? Field.Compare.ordinal()
                : (hood == null ? Field.Hood.ordinal() : Field.values().length);
        if (tapped(UP) || tapped(DOWN)) {
            selection = (selection + (tapped(UP) ? -1 : 1) + n) % n;
            nextRepeat = now + 300;
            return;
        }
        int delta = tapped(RIGHT) ? 1 : (tapped(LEFT) ? -1 : 0);
        double stick = -gamepad1.left_stick_y;
        if (Math.abs(stick) < 0.35) nextRepeat = now;
        else if (delta == 0 && now >= nextRepeat && selected() != Field.PID
                && selected() != Field.FF && selected() != Field.Aim && selected() != Field.Compare) {
            delta = stick > 0 ? 1 : -1;
            nextRepeat = now + (Math.abs(stick) > 0.8 ? 70 : 220);
        }
        if (delta == 0) return;
        switch (selected()) {
            case RPM: manualRPM = Range.clip(manualRPM + 25*delta, 2000, MAX_TARGET); break;
            case PID: usePid = delta > 0; break;
            case FF: useFF = delta > 0; break;
            case kF: kf = Range.clip(kf + delta*0.000001, 0, 0.00030); break;
            case kS: ks = Range.clip(ks + delta*0.001, 0, 0.20); break;
            case kP: kp = Range.clip(kp + delta*0.000005, 0, 0.00050); break;
            case kI: ki = Range.clip(ki + delta*0.00001, 0, 0.00050); break;
            case kD: kd = Range.clip(kd + delta*0.0000001, 0, 0.000005); break;
            case Aim: hiveAim = delta > 0; break;
            case Angle:
                manualAngle = Range.clip(manualAngle + delta, TURRET_HOME-180, TURRET_HOME+180);
                hiveAim = false;
                break;
            case Compare:
                auto.select(delta>0);
                return;
            case Hood:
                if (hood == null) return;
                if (!Double.isFinite(rpm) || Math.abs(rpm) > 100) {
                    status = "Wait for wheel to stop";
                    return;
                }
                double current = Double.isFinite(hoodPos) ? hoodPos : hood.getPosition();
                if (!(current >= HOOD_MIN && current <= HOOD_MAX)) {
                    status = "Check hood start / limits";
                    return;
                }
                hoodPos = Range.clip(current + delta*0.01, HOOD_MIN, HOOD_MAX);
                hood.setPosition(hoodPos);
                break;
        }
        updateAimTarget();
        status = "Changed locally";
        mark("EDIT_" + selected());
        if (running) newStep();
    }

    // The session gains stay untouched until the driver accepts a result.
    // Run each candidate against the same feedforward and starting speed.
    private static final class Gains {
        final double p, i, d;
        Gains(double p, double i, double d) { this.p=p; this.i=i; this.d=d; }
        boolean matches(double p, double i, double d) {
            return this.p==p && this.i==i && this.d==d;
        }
        String label() { return fmt("%.6f / %.5f / %.7f",p,i,d); }
    }

    // Lower scores are better. The first term is a time-weighted absolute
    // error so a slower loop doesn't earn a better score by sampling less.
    private static final class Response {
        int samples, tail;
        long last, inside, settled, clippedMs;
        double area, peak, sum, squares, tailAbs, score, noise;
        boolean valid;
        void reset() {
            samples=tail=0;
            last=clippedMs=0;
            inside=settled=-1;
            area=peak=sum=squares=tailAbs=0;
            score=noise=Double.NaN;
            valid=false;
        }
        void sample(long ms, double error, boolean clipped) {
            long dt = ms-last;
            last=ms;
            if (clipped) clippedMs+=dt;
            samples++;
            area += dt*Math.abs(error);
            peak = Math.max(peak,-error);
            if (Math.abs(error) > BAND) inside=-1;
            else {
                if (inside<0) inside=ms;
                if (settled<0 && ms-inside>=150) settled=ms;
            }
            if (ms>=950) {
                tail++;
                sum+=error;
                squares+=error*error;
                tailAbs+=Math.abs(error);
            }
        }
        boolean finish() {
            if (samples<18 || tail<6 || last==0) return false;
            double bias=sum/tail;
            noise=Math.sqrt(Math.max(0,squares/tail-bias*bias));
            score=area/last + tailAbs/tail + noise + 0.50*peak
                    + 0.04*(settled<0 ? last+500 : settled) + 0.1*clippedMs;
            valid=Double.isFinite(score) && settled>=0 && tailAbs/tail<=BAND
                    && noise<=45 && peak<=150 && clippedMs<=150;
            return Double.isFinite(score);
        }
    }

    private final AutoPID auto = new AutoPID();
    private final class AutoPID {
        // Trials 0..5 screen at 3600. Trial 6 repeats the original settings,
        // trial 7 repeats the finalist. Each repeat tests two new setpoints.
        final Response response=new Response();
        final double[] validation=new double[2];
        final double[] basePeak=new double[2];
        final Gains prep=new Gains(0.0001,0,0);
        Gains base, candidate, best, result;
        int trial, phase;
        double baseScore=Double.NaN, bestScore=Double.NaN;
        double validationBase=Double.NaN, validationNew=Double.NaN;
        double startRPM, seed, fixedF, fixedS;
        boolean advance, passed, baselineValid;
        long lastSample;
        String outcome="No comparison yet";

        boolean begin() {
            if (Math.abs(rpm)>100) { halt("Let wheel stop first"); return false; }
            if (!(kf>0 && ks>=0 && kp>=0 && kp<=0.0005 && ki>=0 && ki<=0.0005
                    && kd>=0 && kd<=0.000005 && kf*3750+ks<POWER_LIMIT)) {
                halt("Check gains / run Sweep"); return false;
            }
            base=new Gains(kp,ki,kd);
            result=null;
            best=null;
            clearShots();
            fixedF=kf;
            fixedS=ks;
            seed=Range.clip(kp,0.00005,0.00012);
            trial=phase=0;
            candidate=base;
            baseScore=bestScore=validationBase=validationNew=Double.NaN;
            passed=true;
            advance=false;
            outcome="Testing";
            lastSample=now;
            return true;
        }

        Gains active() { return phase==0 ? prep : candidate; }
        double goal() { return phase==0 ? 3100 : trial<6 ? 3600 : phase==1 ? 3450 : 3750; }
        String stage() { return phase==0 ? "prepare" : trial<6 ? "screen" : trial==6 ? "baseline" : "retest"; }

        Gains nextGains() {
            switch (trial) {
                case 1: return new Gains(seed*0.5,0,0);
                case 2: return new Gains(seed*1.5,0,0);
                case 3: return new Gains(seed*2,0,0);
                case 4: return new Gains(best.p,best.i,best.d==0 ? 0.0000005 : 0);
                case 5: return new Gains(best.p,best.i==0 ? 0.0005 : 0,best.d);
                case 6: return base;
                default: return best;
            }
        }

        // Defer transitions by one loop so the CSV row always describes the
        // gains that produced this command, including the final scored row.
        void beforeControl() {
            if (now-lastSample>120) { halt("PID sampling gap"); return; }
            lastSample=now;
            if (!advance) return;
            advance=false;
            if (phase==0) phase=1;
            else if (trial>=6 && phase==1) phase=2;
            else {
                phase=0;
                trial++;
                candidate=nextGains();
            }
            newStep();
        }

        void observe(boolean clipped) {
            long elapsed=now-stepStart;
            double err=target-rpm;
            if (now>=nextScreen) status=fmt("%d/8 %s  %.0f RPM",trial+1,stage(),target);
            if (phase==0) {
                if (elapsed<(trial==0 ? 2300 : 1150)) return;
                if (!stats.stable() || Math.abs(stats.mean-3100)>120 || clipped) {
                    // The first part of a cooldown can still be in the rolling window.
                    if (elapsed<(trial==0 ? 3200 : 1850)) return;
                    halt("Unstable start - check Sweep");
                    return;
                }
                if (trial==0) startRPM=stats.mean;
                if (Math.abs(stats.mean-startRPM)>45 || Math.abs(rpm-startRPM)>85) {
                    halt("Inconsistent starting RPM");
                    return;
                }
                advance=true;
                return;
            }
            response.sample(elapsed,err,clipped);
            if (err < -300 || (elapsed>=650 && (err>450 || response.clippedMs>400))) {
                halt("PID response out of range");
                return;
            }
            if (elapsed<1450) return;
            if (!response.finish()) { halt("Too few PID samples"); return; }
            mark(response.valid ? "PID_SCORE" : "PID_POOR");
            if (trial<6) {
                if (trial==0) {
                    baselineValid=response.valid;
                    baseScore=response.score;
                    bestScore=baseScore;
                    best=base;
                } else if (response.valid && response.score<bestScore) {
                    bestScore=response.score;
                    best=candidate;
                }
                if (trial==5 && !(bestScore<=baseScore*0.95 && best!=base)) {
                    complete(false, baselineValid ? "Keep current - no clear gain" : "No valid improvement - check Sweep");
                    return;
                }
            } else if (trial==6) {
                validation[phase-1]=response.score;
                basePeak[phase-1]=response.peak;
                if (phase==2) validationBase=(validation[0]+validation[1])/2;
            } else {
                int i=phase-1;
                passed &= response.valid && response.score<=validation[i]*1.05
                        && response.peak<=basePeak[i]+25;
                if (phase==1) validationNew=response.score;
                else {
                    validationNew=(validationNew+response.score)/2;
                    passed &= validationNew<=validationBase*0.95;
                    complete(passed, passed ? "Candidate ready - Cross to try" : "Keep current - retest failed");
                    return;
                }
            }
            advance=true;
        }

        void complete(boolean accept, String message) {
            outcome=message;
            result=accept ? best : null;
            mark(accept ? "PID_RECOMMEND" : "PID_KEEP");
            writeRow();
            event="";
            halt(message);
        }

        // Count only the first dip after a driver feed command while the gate
        // is open. A detected RPM dip is not proof that a pollen was scored.
        final long[] recoverySum=new long[2];
        final int[] recoveryCount=new int[2];
        long feedAt=-1;
        double shotTarget=Double.NaN;
        boolean sawDip;
        void clearShots() {
            recoverySum[0]=recoverySum[1]=0;
            recoveryCount[0]=recoveryCount[1]=0;
            feedAt=-1;
            sawDip=false;
        }
        void trackShot(boolean started, long previousDrop) {
            if (!compatible()) return;
            if (shotTarget!=target) {
                clearShots();
                shotTarget=target;
            }
            if (previousDrop>=0 && stats.drop<0 && sawDip) {
                String who=profile();
                if (who.equals("baseline") || who.equals("candidate")) {
                    int k=who.equals("baseline") ? 0 : 1;
                    recoveryCount[k]++;
                    recoverySum[k]+=stats.recovered;
                    mark("FEED_RECOVERED");
                }
                sawDip=false;
            }
            if (feedAt>=0 && now-feedAt>1500) feedAt=-1;
            if (feedAt>=0 && previousDrop<0 && stats.drop>=0) {
                sawDip=true;
                feedAt=-1;
            }
            if (started && stats.ready && !sawDip) feedAt=now;
        }
        String average(int k) {
            return recoveryCount[k]==0 ? "--" : (recoverySum[k]/recoveryCount[k])+" ms ("+recoveryCount[k]+")";
        }

        boolean compatible() { return result!=null && fixedF==kf && fixedS==ks; }

        String profile() {
            if (!compatible() || !usePid || !useFF) return "local";
            if (result.matches(kp,ki,kd)) return "candidate";
            if (base.matches(kp,ki,kd)) return "baseline";
            return "custom";
        }

        void toggle() {
            if (!compatible()) { status="No matching result - run Auto PID"; return; }
            select(!result.matches(kp,ki,kd));
        }

        void select(boolean proposed) {
            if (!compatible()) { status="Run Auto PID with this feedforward"; return; }
            Gains choice=proposed ? result : base;
            kp=choice.p; ki=choice.i; kd=choice.d;
            usePid=useFF=true;
            status="Session PID: "+profile();
            mark("LOAD_"+profile());
        }
    }

    private boolean automatic() { return test==Test.SWEEP || test==Test.AUTO_PID; }
    private boolean comparing() { return test==Test.AUTO_PID && running; }

    private void beginRun() {
        if (gamepad1.right_bumper || gamepad1.left_bumper || gamepad1.square) {
            halt("Release feed controls first");
            return;
        }
        if (test == Test.AUTO_PID && !auto.begin()) return;
        if (!automatic() && !usePid && !useFF) {
            halt("Enable PID or FF");
            return;
        }
        if (test == Test.SWEEP) {
            if (Math.abs(rpm) > 100) { halt("Let wheel stop first"); return; }
            if (!(kf > 0 && ks >= 0)) { halt("Check kF / kS"); return; }
            fitF = fitS = r2 = Double.NaN;
            level = 0;
        }
        running = true;
        runStart = now;
        newStep();
        mark("START");
    }

    private boolean pidActive() { return test == Test.AUTO_PID || (test != Test.SWEEP && usePid); }
    private boolean ffActive() { return automatic() || useFF; }

    private void newStep() {
        stepPending = false;
        stepStart = now;
        target = test == Test.SWEEP ? LEVELS[level] : manualRPM;
        controller.reset();
        if (comparing()) {
            target=auto.goal();
            auto.response.reset();
            Gains g=auto.active();
            controller.setPID(g.p,g.i,g.d);
        } else controller.setPID(kp, ki, kd);
        stats.reset();
        mark("STEP");
    }

    private void runWheel() {
        if (!Double.isFinite(volts) || volts < 9 || volts > 16 ||
                !Double.isFinite(rpm) || !(ticksPerRev > 0) || rpm < -100 || rpm > RPM_TRIP) {
            halt("Check voltage / speed / encoder");
            return;
        }
        if (now-runStart >= 30000 || (now-runStart > 800 && rpm < 200)) {
            halt("Timeout / no wheel speed");
            return;
        }
        if (comparing()) {
            auto.beforeControl();
            if (!running) return;
        }
        if (stepPending) newStep();
        if (test == Test.MANUAL) {
            edit();
            if (!useFF && !usePid) { halt("Both controls off"); return; }
        }
        feedback = pidActive() ? controller.calculate(rpm, target) : 0;
        ff = ffActive() ? kf*target + ks : 0;
        double command = (ff + feedback) * REFERENCE_VOLTS / volts;
        if (!Double.isFinite(command)) { halt("Bad gains"); return; }
        if (test == Test.SWEEP && (command >= POWER_LIMIT || command <= 0)) {
            halt("Sweep clipped - check battery / gains");
            return;
        }
        power = Range.clip(command, 0, POWER_LIMIT);
        wheel.setPower(power);
        long previousDrop=stats.drop;
        stats.add(now, rpm, target);
        if (test==Test.SHOTS && previousDrop>=0 && stats.drop<0) mark("RPM_RECOVERED");
        status = command > POWER_LIMIT ? "Power capped" : "Running";
        if (now-runStart > 25000)
            status = "Auto-stop in " + ((30000-(now-runStart)+999)/1000) + " s";
        if (comparing()) auto.observe(command>=POWER_LIMIT || command<=0);
        else if (test == Test.SWEEP) sweep();
        else if (test == Test.SHOTS) {
            boolean wasFeeding=gateOpen && intakeDir>0;
            shotControls();
            auto.trackShot(!wasFeeding && gateOpen && intakeDir>0, previousDrop);
        }
    }

    // No automatic firing, RPM lockout or automatic re-close on lost alignment.
    private void shotControls() {
        if (tapped(SQUARE) && gate != null) {
            setGate(!gateOpen);
            if (gateOpen) gateStart = now;
            mark(gateOpen ? "OPEN" : "CLOSE");
        }
        int dir = gamepad1.right_bumper == gamepad1.left_bumper ? 0
                : gamepad1.right_bumper ? 1 : -1;
        if (intake == null) dir = 0;
        if (dir != intakeDir) {
            if (dir > 0) intake.StartIntake();
            else if (dir < 0) intake.StartOuttake();
            else intake.StopIntake();
            intakeDir = dir;
            mark(dir > 0 ? "INTAKE" : dir < 0 ? "REVERSE" : "INTAKE_OFF");
        }
        if (gate == null || intake == null) status = "Check gate / intake config";
    }

    private void setGate(boolean open) {
        if (gate != null) gate.setPosition(open ? TransferGate.gConfig.openPos
                : TransferGate.gConfig.closePos);
        gateOpen = gate != null && open;
    }

    private void halt(String reason) {
        if (comparing() && auto.outcome.equals("Testing")) auto.outcome="Aborted - no result";
        if (running || aiming) mark("STOP_" + reason);
        if (wheel != null) wheel.setPower(0);
        if (intake != null) intake.StopIntake();
        if (turret != null) turret.Stop();
        if (gateOpen) setGate(false);
        intakeDir = 0;
        auto.feedAt=-1;
        auto.sawDip=false;
        running = aiming = false;
        locked = true;
        power = feedback = ff = 0;
        status = reason;
    }

    // Collect a full second of stable measured RPM after spin-up. The motor
    // model is power at 12.5 V = kF * MEASURED rpm + kS at steady speed.
    private void sweep() {
        long age = now - stepStart;
        status = "Sweep " + (level+1) + "/" + LEVELS.length + (age < 1700 ? " spin up" : " sampling");
        if (age > 5500) { halt("Unstable data - no fit"); return; }
        if (age < 2700 || !stats.stable()) return;
        measured[level] = stats.mean;
        drive[level] = power * volts / REFERENCE_VOLTS;
        mark("POINT_" + (level+1));
        if (++level < LEVELS.length) {
            // Log this point with the power that actually produced it.
            stepPending = true;
            return;
        }
        writeRow();
        event = "";
        halt("Sweep complete");
        calculateFit();
    }

    private void calculateFit() {
        int n = LEVELS.length;
        double mx=0, my=0, xx=0, xy=0, yy=0;
        for (int i=0; i<n; i++) {
            mx += measured[i]/n;
            my += drive[i]/n;
            if (i > 0 && measured[i]-measured[i-1] < 50) {
                status = "No fit - check RPM spacing";
                return;
            }
        }
        for (int i=0; i<n; i++) {
            double a = measured[i]-mx, b = drive[i]-my;
            xx += a*a;
            xy += a*b;
            yy += b*b;
        }
        double f = xy/xx, s = my - f*mx;
        r2 = xy*xy/(xx*yy);
        if (!(r2 >= 0.99 && f > 0 && f <= 0.00030 && s >= 0 && s <= 0.20
                && f*MAX_TARGET+s < POWER_LIMIT)) {
            status = "Fit rejected - inspect CSV";
            mark("REJECT");
            return;
        }
        fitF = f;
        fitS = s;
        status = "Fit ready - Manual + Cross to try";
        mark("FIT");
    }

    private void loadFit() {
        if (!Double.isFinite(fitF)) { status = "No valid fit"; return; }
        kf = fitF;
        ks = fitS;
        useFF = true;
        status = "Fit loaded locally";
        mark("LOAD_FIT");
    }

    // Last second of samples. Recovery = a drop below the band after being
    // ready, followed by 150 ms continuously back inside. No ball sensor assumed.
    private static class Stats {
        final double[] values = new double[160];
        final long[] times = new long[160];
        int count, head;
        long inBand, drop, recovered, last, span;
        boolean everReady, ready;
        double mean, sd, peakOver, drift;
        Stats() { reset(); }
        void reset() {
            head = count = 0;
            last = inBand = drop = recovered = -1;
            mean = sd = drift = Double.NaN;
            span = 0;
            peakOver = 0;
            everReady = ready = false;
        }
        void add(long t, double v, double goal) {
            peakOver = Math.max(peakOver, v-goal);
            if (Math.abs(goal-v) <= BAND) {
                if (inBand < 0) inBand = t;
                ready = t-inBand >= 150;
                if (ready) {
                    everReady = true;
                    if (drop >= 0) { recovered = t-drop; drop = -1; }
                }
            } else {
                if (everReady && v < goal-BAND && drop < 0) drop = t;
                ready = false;
                inBand = -1;
            }
            if (last >= 0 && t-last < 10) return;
            last = t;
            while (count > 0 && t-times[head] > 1000) {
                head = (head+1)%values.length;
                count--;
            }
            int pos = (head+count)%values.length;
            values[pos] = v;
            times[pos] = t;
            count++;
            span = t-times[head];
            double sum=0, squares=0, early=0;
            int half = count/2;
            for (int i=0; i<count; i++) {
                double a = values[(head+i)%values.length];
                sum += a;
                squares += a*a;
                if (i < half) early += a;
            }
            mean = sum/count;
            sd = Math.sqrt(Math.max(0, squares/count - mean*mean));
            drift = half == 0 ? Double.NaN : Math.abs(early/half - (sum-early)/(count-half));
        }
        boolean stable() { return count >= 12 && span >= 850 && sd <= 45 && drift <= 30; }
    }

    private String fieldValue() {
        switch (selected()) {
            case RPM: return fmt("%.0f", manualRPM);
            case PID: return usePid ? "on" : "off";
            case FF: return useFF ? "on" : "off";
            case kF: return fmt("%.8f", kf);
            case kS: return fmt("%.6f", ks);
            case kP: return fmt("%.6f", kp);
            case kI: return fmt("%.6f", ki);
            case kD: return fmt("%.7f", kd);
            case Compare: return auto.compatible() ? auto.profile() : "Run Auto PID first";
            case Aim: return hiveAim ? "HIVE" : "manual";
            case Angle: return fmt("%.2f deg", manualAngle);
            case Hood: return Double.isFinite(hoodPos) ? fmt("%.2f", hoodPos) : "unset";
            default: return "";
        }
    }

    private static String fmt(String format, Object... args) {
        return String.format(Locale.US, format, args);
    }
    private double turretAngle() { return turret == null ? Double.NaN : turret.currentAngle; }

    private void display() {
        telemetry.addData(test.name(), status);
        if (locked) telemetry.addLine("Release triggers, Square, bumpers and Circle.");
        if (!automatic()) telemetry.addData("> " + selected(), fieldValue());
        if (test==Test.AUTO_PID) {
            telemetry.addData("PID comparison", auto.outcome);
            telemetry.addData("Session P / I / D", new Gains(kp,ki,kd).label());
            telemetry.addData("Fixed kF / kS", "%.8f / %.6f",kf,ks);
            if (running) telemetry.addData("Testing P / I / D",auto.active().label());
            if (Double.isFinite(auto.baseScore))
                telemetry.addData("Screen original / best", "%.1f / %.1f",auto.baseScore,auto.bestScore);
            if (Double.isFinite(auto.validationBase) && !running && !auto.outcome.startsWith("Aborted"))
                telemetry.addData("Retest original / best", "%.1f / %.1f",auto.validationBase,auto.validationNew);
            if (auto.compatible()) {
                telemetry.addData("Suggested P / I / D",auto.result.label());
                telemetry.addLine("Cross toggles candidate / baseline. Lower score wins.");
            } else if (auto.result!=null) telemetry.addLine("Feedforward changed. Rerun comparison.");
            else if (!running) telemetry.addLine("Empty wheel only. Hold RT for up to 30 s.");
        }
        telemetry.addData("RPM actual / target", "%.0f / %.0f", rpm,
                running ? target : automatic() ? 0 : manualRPM);
        telemetry.addData("Battery / power", "%.2f V / %.1f%%", volts, 100*power);
        if (test == Test.SHOTS) {
            telemetry.addData("Gate / intake", "%s / %s",
                    gate == null ? "absent" : gateOpen ? "OPEN" : "closed",
                    intake == null ? "absent" : intakeDir>0 ? "IN" : intakeDir<0 ? "OUT" : "off");
            telemetry.addData("RPM in band / gate ms", "%b / %d", running && stats.ready,
                    gateOpen ? now-gateStart : 0);
            telemetry.addData("Turret / target / error", "%.1f / %.1f / %.1f",
                    turretAngle(), aimTarget, aimError);
            telemetry.addData("PID choice",auto.profile());
            if (auto.compatible() && auto.shotTarget==manualRPM)
                telemetry.addData("Recovery base / candidate",auto.average(0)+" / "+auto.average(1));
            telemetry.addData("Hits / attempts", "%d / %d", hits, hits+misses);
        }
        telemetry.addData(stats.stable() ? "Settled mean / SD" : "Window mean / SD", "%.1f / %.1f", stats.mean, stats.sd);
        if (test == Test.SHOTS && hood != null) telemetry.addData("Hood command", hoodPos);
        telemetry.addData("Peak over / recovery ms", "%.0f / %s", stats.peakOver,
                stats.drop >= 0 ? "waiting" : stats.recovered < 0 ? "--" : ""+stats.recovered);
        telemetry.addData("PID / feedforward", "%b / %b", pidActive(), ffActive());
        if (Double.isFinite(fitF))
            telemetry.addData("Fit kF / kS / R2", "%.8f / %.5f / %.4f", fitF, fitS, r2);
        if (test == Test.SWEEP) {
            for (int i=0; i<level; i++) telemetry.addData("At "+LEVELS[i]+" RPM", "%.1f measured", measured[i]);
        }
        telemetry.addData(blue ? "Blue" : "Red", pinpoint == null ? "no Pinpoint"
                : !pinpoint.isReady() ? "not ready" : referenced ? "field" : "local only - L3 at start");
        telemetry.addData("X / Y (in) / heading", "%.2f / %.2f / %.1f", x,y,heading);
        if (poseOK) {
            telemetry.addData("Pivot X, Y (in)", "%.2f, %.2f", aim.pivotX, aim.pivotY);
            telemetry.addData("Pivot to hive / LUT RPM", "%.2f in / %.0f", distance, Shooter.rpmComp(distance));
        }
        if (test != Test.SHOTS) telemetry.addData("Turret deg", turretAngle());
        telemetry.addLine("Triangle: test | RT: hold to run | Circle: stop");
        if (!automatic()) telemetry.addLine("D-pad up/down: select | left/right or stick Y: edit");
        if (test == Test.SHOTS) {
            telemetry.addLine("LT only: aim | RT + Square: gate | hold RB/LB: in/out");
            telemetry.addLine("Release RT to edit | Cross: hit | R3: miss");
        } else if (test == Test.MANUAL) telemetry.addLine("Cross while stopped: load valid fit for this session");
        telemetry.addData("CSV", fileName);
        telemetry.update();

        TelemetryPacket packet = new TelemetryPacket();
        if (Double.isFinite(rpm)) packet.put("rpmActual", rpm);
        packet.put("rpmTarget", running ? target : 0);
        packet.put("rpmError", running ? target-rpm : 0);
        packet.put("commandedPower", power);
        if (Double.isFinite(volts)) packet.put("batteryV", volts);
        packet.put("pidPower", feedback);
        packet.put("ffPower", ff);
        packet.put("kF", kf); packet.put("kS", ks);
        packet.put("kP", comparing() ? auto.active().p : kp);
        packet.put("kI", comparing() ? auto.active().i : ki);
        packet.put("kD", comparing() ? auto.active().d : kd);
        if (comparing()) packet.put("trial",auto.trial+1);
        if (Double.isFinite(auto.bestScore)) packet.put("bestScore",auto.bestScore);
        packet.put("intake", intakeDir);
        packet.put("gateOpen", gateOpen ? 1 : 0);
        if (Double.isFinite(stats.mean)) packet.put("meanRPM", stats.mean);
        if (poseOK) {
            packet.put("distanceIn", distance);
            packet.put("xIn", x); packet.put("yIn", y); packet.put("headingDeg", heading);
        }
        if (turret != null) packet.put("turretDeg", turretAngle());
        if (Double.isFinite(aimError)) packet.put("turretError", aimError);
        if (Double.isFinite(fitF)) { packet.put("fitF", fitF); packet.put("fitS", fitS); }
        FtcDashboard.getInstance().sendTelemetryPacket(packet);
    }

    private void mark(String name) { event += (event.isEmpty() ? "" : "|") + name; }

    private void openLog() {
        try {
            File folder = new File(AppUtil.FIRST_FOLDER, "ShooterTuning");
            if (!folder.isDirectory() && !folder.mkdirs()) throw new IOException("directory");
            fileName = "tune-" + System.currentTimeMillis() + ".csv";
            File file = new File(folder, fileName);
            if (!file.createNewFile()) throw new IOException("name collision");
            log = new BufferedWriter(new FileWriter(file));
            log.write("ms,test,event,run,requestedRPM,targetRPM,measuredRPM,errorRPM,batteryV,power,"
                    + "pidPower,ffPower,pidOn,ffOn,kP,kI,kD,kF,kS,meanRPM,sdRPM,peakOverRPM,recoveryMs,"
                    + "blue,fieldPose,xIn,yIn,headingDeg,hiveX,hiveY,distanceIn,turretDeg,aimDeg,aimErrorDeg,"
                    + "hoodCmd,gateOpen,intake,hits,misses,fitF,fitS,rSquared,"
                    + "profile,trial,stage,score,settleMs,tailSD,clippedMs,baseScore,bestScore,"
                    + "baseRetest,newRetest,recommendedP,recommendedI,recommendedD\n");
            log.flush();
        } catch (IOException | SecurityException e) { logFailure(); }
    }

    private void writeRow() {
        if (log == null) return;
        try {
            boolean scoring=comparing() && Double.isFinite(auto.response.score);
            Gains result=auto.compatible() ? auto.result : null;
            Object[] cells = {now,test,event,running,manualRPM,running ? target : 0,rpm,
                    running ? target-rpm : Double.NaN,volts,power,feedback,ff,pidActive(),ffActive(),
                    comparing() ? auto.active().p : kp,comparing() ? auto.active().i : ki,
                    comparing() ? auto.active().d : kd,kf,ks,stats.mean,stats.sd,stats.peakOver,stats.recovered,
                    blue,poseOK,x,y,heading,gx,gy,distance,turretAngle(),aimTarget,aimError,
                    hoodPos,gateOpen,intakeDir,hits,misses,fitF,fitS,r2,
                    comparing() ? "auto" : auto.profile(),comparing() ? auto.trial+1 : "",
                    comparing() ? auto.stage() : "",scoring ? auto.response.score : "",
                    scoring ? auto.response.settled : "",scoring ? auto.response.noise : "",
                    scoring ? auto.response.clippedMs : "",auto.baseScore,auto.bestScore,
                    auto.validationBase,auto.validationNew,result==null ? "" : result.p,
                    result==null ? "" : result.i,result==null ? "" : result.d};
            StringBuilder line = new StringBuilder(384);
            for (int i=0; i<cells.length; i++) {
                if (i>0) line.append(',');
                if (cells[i] instanceof Double && !Double.isFinite((Double)cells[i])) continue;
                line.append(cells[i]);
            }
            log.write(line.append('\n').toString());
            if (!event.isEmpty()) log.flush();
        } catch (IOException e) { logFailure(); }
    }

    private void logFailure() {
        fileName = "CSV unavailable - use Dashboard";
        if (log != null) try { log.close(); } catch (IOException ignored) { }
        log = null;
    }

    @Override public void stop() {
        event = "END";
        now = (System.nanoTime()-epoch)/1000000L;
        halt("OpMode stopped");
        writeRow();
        if (log != null) try { log.close(); } catch (IOException ignored) { }
        log = null;
    }
}
