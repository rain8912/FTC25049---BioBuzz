//package org.firstinspires.ftc.teamcode.Auton;

//import com.pedropathing.api.Paths;
//import com.pedropathing.api.PoseFactory;
//import com.pedropathing.follower.Follower;
//import com.pedropathing.math.Pose;
//import com.pedropathing.paths.Path;
//import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
//import com.qualcomm.robotcore.eventloop.opmode.OpMode;
//import com.qualcomm.robotcore.util.ElapsedTime;

//import org.firstinspires.ftc.teamcode.Servo.FlowerRamp;
//import org.firstinspires.ftc.teamcode.Servo.TransferGate;
//import org.firstinspires.ftc.teamcode.Teleop.Subsystems.Intake;
//import org.firstinspires.ftc.teamcode.Teleop.Subsystems.Shooter;
//import org.firstinspires.ftc.teamcode.pedro.Constants;

//@Autonomous(name = "Solo Bottom 1 Tip", group = "Autonomous")
//public class SoloBottom1Tip extends OpMode {

//    private Follower follower;

//    private Shooter shooter;
//    private Intake intake;
//    private TransferGate gate;
//    private FlowerRamp flowerRamp;

//    private final PoseFactory poseFactory = PoseFactory.degrees();

//    private final Pose start = poseFactory.of(81.5778, 8.0718, 90);
//    private final Pose path1 = poseFactory.of(81.4275, 17.6725, 90);
//    private final Pose path1Control1 = poseFactory.of(101.3526, 29.7987, 0);

//    private Path path1Path;

//    public Path path1() {
//        return Paths.curve(start, path1Control1, path1).linear(start, path1);
//        return Paths.line(start, path1).linear(start, path1);
//    }

//    public enum PathState {
//        START_SHOOTER,
//        SPINUP_SHOOTER,
//        OPEN_GATE,
//        SHOOT_PRELOAD,
//        FOLLOW_PATH_1,
//        IDLE
//    }

//    private PathState pathState;
//    private final ElapsedTime actionTimer = new ElapsedTime();
//    private final ElapsedTime opModeTimer = new ElapsedTime();

//    public void buildPaths() {
//        path1Path = path1();
//    }

//    public void setPathState(PathState newState) {
//        pathState = newState;
//        actionTimer.reset();
//    }

//    public void autonomousPathUpdate() {
//        switch (pathState) {
//            case START_SHOOTER:
//                shooter.startShooter();
//                gate.GateClose();
//                setPathState(PathState.SPINUP_SHOOTER);
//                break;

//            case SPINUP_SHOOTER:
                // PACO INCREASE THIS FOR SPIN UP
//                if (shooter.currentVelo >= shooter.rpmThreshold || actionTimer.milliseconds() >= 6000) {
//                    setPathState(PathState.OPEN_GATE);
//                }
//                break;

//            case OPEN_GATE:
//                gate.GateOpen();
//                if (actionTimer.milliseconds() >= 500) {
//                    intake.ShooterIntake();
//                    setPathState(PathState.SHOOT_PRELOAD);
//                }
//                break;

//            case SHOOT_PRELOAD:
                // PACO INCREASE THIS FOR SHOOTING TIME
//                if (actionTimer.milliseconds() >= 5000) {
//                    gate.GateClose();
//                    intake.StopIntake();
//                    shooter.standbyShooter();
//                    follower.follow(path1Path);
//                    setPathState(PathState.FOLLOW_PATH_1);
//                }
//                break;

//            case FOLLOW_PATH_1:
//                if (!follower.isBusy()) {
//                    setPathState(PathState.IDLE);
//                }
//                break;

//            case IDLE:
//                break;
//        }
//    }

//    @Override
//    public void init() {
//        follower = Constants.create(hardwareMap);
//        follower.setPose(start);

//        shooter = new Shooter(hardwareMap);
//        intake = new Intake(hardwareMap);
//        gate = new TransferGate(hardwareMap);
//        flowerRamp = new FlowerRamp(hardwareMap);

//        gate.GateClose();
//        flowerRamp.OpenPos();

//        buildPaths();
//    }

//    @Override
//    public void init_loop() {
//    }

//    @Override
//    public void start() {
//        opModeTimer.reset();
//        setPathState(PathState.START_SHOOTER);
//    }

//    @Override
//    public void loop() {
//        follower.update();
//        shooter.update();

//        double elapsedSeconds = opModeTimer.seconds();
//        if (elapsedSeconds < 4.5) {
//            telemetry.addData("Start delay (s)", "%.1f", 4.5 - elapsedSeconds);
//            telemetry.update();
//            return;
//        }

//        autonomousPathUpdate();

//        telemetry.addData("Path State", pathState);
//        telemetry.addData("x", follower.pose().x());
//        telemetry.addData("y", follower.pose().y());
//        telemetry.addData("heading", follower.pose().heading());
//        telemetry.addData("Shooter RPM", shooter.currentVelo);
//        telemetry.addData("Target RPM", Shooter.sConfig.targetVelo);

//        if (follower.currentPath() != null) {
//            telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
//            telemetry.addData("Path number", follower.pathIndex());
//        }

//        telemetry.update();
//    }
//}