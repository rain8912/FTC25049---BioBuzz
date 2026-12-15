package org.firstinspires.ftc.teamcode.Auton;

import com.pedropathing.api.Paths;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import com.pedropathing.follower.Follower;

import org.firstinspires.ftc.teamcode.Servo.FlowerRamp;
import org.firstinspires.ftc.teamcode.Servo.TransferGate;
import org.firstinspires.ftc.teamcode.Teleop.Subsystems.Intake;
import org.firstinspires.ftc.teamcode.Teleop.Subsystems.MechDrive;
import org.firstinspires.ftc.teamcode.Teleop.Subsystems.Shooter;
import org.firstinspires.ftc.teamcode.Vision.AutonLimeLight;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static com.pedropathing.ivy.groups.Groups.race;

import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.conditional;
import static com.pedropathing.ivy.groups.Groups.repeat;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.parallel;


//RPM VERIFIER (IF RPM NEVER REACGES TARGET RPM, GO PARK)
//INTAKE POLLEN CHECK (IF POLLEN ISNT BEING INTAKEN, BACK UP AND GO FORWARD AGAIN)
//MAYBE SWITCH TO SWITCH CASES INSTEAD OF SEQUIENTIAL AUTON

//VERIFY PEDRO SSTARTS AT AROUND X = 83.09, Y = 132.95, HEADING = 270 DURING INIT
@Autonomous (name = "solo start 2 tip")

public class SoloTop2Tip extends OpMode{

    private Follower follower;
    private final PoseFactory p = PoseFactory.degrees();

    private final Pose start = p.of(83.0884, 132.9522, 270);
    private final Pose startToFlower1 = p.of(131.4994, 94.7687, 0);
    private final Pose flower1ToShootStart = p.of(131.4994, 94.7687, 0);
    private final Pose flower1ToShoot = p.of(83.1995, 132.7668, 270);

    //if tipped
    private final Pose shoot1ToShoot2iIfTippedStart = p.of(83.1995, 132.7668, 270);
    private final Pose shoot1ToShoot2IfTipped = p.of(82.7025, 8.1597, 90);
    private final Pose shoot1ToShoot2IfTippedControl1 = p.of(76.0966, 36.2864, 0);

    private final Pose tippedBackUpFromShootStart = p.of(82.7025, 8.1597, 90);
    private final Pose tippedBackUpFromShoot = p.of(82.5549, 32.1162, 90);

    private final Pose tippedRotateToFlowerStart = p.of(82.5549, 32.1162, 90);
    private final Pose tippedRotateToFlower = p.of(94.1282, 12.2558, 270);

    private final Pose tippedBackUpFromFlowerStart = p.of(94.4845, 8.5371, 270);
    private final Pose tippedBackUpFromFlower = p.of(94.4576, 24.6652, 270);

    private final Pose moveInToFlowerStart = p.of(94.1282, 12.2558, 270);
    private final Pose moveInToFlower = p.of(94.4845, 8.5371, 270);

    private final Pose tippedShoot3Start = p.of(94.4576, 24.6652, 270);
    private final Pose tippedShoot3 = p.of(111.1, 22.4431, 125);

    private final Pose tippedToParkStart = p.of(111.1, 22.4431, 125);
    private final Pose tippedToPark = p.of(133.2411, 21.2657, 90);


    //if not tipped
    private final Pose shoot1toShoot2IfNotTippedStart = p.of(83.0884, 132.9522, 270);
    private final Pose shoot1toShoot2IfNotTipped = p.of(94.2818, 9.9348, 270);
    private final Pose shoot1toShoot2IfNotTippedControl1 = p.of(68.6782, 70.022, 0);

    private final Pose backAwayFromFlower2 = p.of(94.4584, 23.069, 270);
    private final Pose toShoot3Start = p.of(94.4584, 23.069, 270);
    private final Pose toShoot3 = p.of(112.1636, 16.1035, 130);

    private final Pose notTippedParkStart = p.of(112.1636, 16.1035, 0);
    private final Pose notTippedPark = p.of(133.3191, 20.4318, 90);

    public Path StartToFlower1() {
        return Paths.line(start, startToFlower1).linear(start, startToFlower1);
    }
    public Path Flower1ToStart() {
        return Paths.line(flower1ToShootStart, flower1ToShoot).linear(flower1ToShootStart, flower1ToShoot);
    }

    public Path TippedBackingUpFromFlower() {
        return Paths.line(tippedBackUpFromFlowerStart, tippedBackUpFromFlower).linear(tippedBackUpFromFlowerStart, tippedBackUpFromFlower);
    }

    public Path TippedFlowerToShoot3() {
        return Paths.line(tippedShoot3Start, tippedShoot3).linear(tippedShoot3Start, tippedShoot3);
    }

    public Path TippedToPark() {
        return Paths.line(tippedToParkStart, tippedToPark).linear(tippedToParkStart, tippedToPark);
    }
    //Tipped
    public Path Shoot1ToShoot2IfTipped() {
        return Paths.curve(shoot1ToShoot2iIfTippedStart, shoot1ToShoot2IfTippedControl1, shoot1ToShoot2IfTipped).linear(shoot1ToShoot2iIfTippedStart, shoot1ToShoot2IfTipped);
    }

    public Path TippedBackingUpFromShoot() {
        return Paths.line(tippedBackUpFromShootStart, tippedBackUpFromShoot).linear(tippedBackUpFromShootStart, tippedBackUpFromShoot);
    }

    public Path RotateToFlower2() {
        return Paths.line(tippedRotateToFlowerStart, tippedRotateToFlower).linear(tippedRotateToFlowerStart, tippedRotateToFlower);
    }

    public Path MoveInToFlower() {
        return Paths.line(moveInToFlowerStart, moveInToFlower).linear(moveInToFlowerStart,moveInToFlower);
    }



    //Not Tipped
    public Path Shoot1ToShoot2IfNotTipped() {
        return Paths.curve(shoot1toShoot2IfNotTippedStart, shoot1toShoot2IfNotTippedControl1, shoot1toShoot2IfNotTipped).linear(shoot1toShoot2IfNotTippedStart, shoot1toShoot2IfNotTipped);
    }

    public Path BackingUp() {
        return Paths.line(shoot1toShoot2IfNotTipped, backAwayFromFlower2).constant(backAwayFromFlower2);
    }
    public Path ToShoot3() {
        return Paths.line(toShoot3Start, toShoot3).linear(toShoot3Start, toShoot3);
    }
    public Path NotTippedPark() {
        return Paths.line(notTippedParkStart, notTippedPark).linear(notTippedParkStart, notTippedPark);
    }


    private double wigglePower;

    private Command wiggle() {
        return sequential(
                repeat(sequential(
                        instant(() -> wigglePower = 0.25),
                        waitMs(100),
                        instant(() -> wigglePower = -0.25),
                        waitMs(100)
                ), 3),
                instant(() -> {
                    wigglePower = 0;
                    drive.wiggle(0);
                    intake.StopIntake();
                })
        );
    }

    private Command autoRoutine() {
        return sequential(

                parallel(
                        instant(() -> shooter.startShooter()),
                        instant(() -> limelight.safetyTimer = 0),
                        race(
                                waitUntil(() -> orientate.Rotate(blueAlliance)),
                                waitMs(1000)
                        )
                ),

                instant(() -> orientate.stopMotors()),
                waitUntil(() -> shooter.currentVelo >= shooter.rpmThreshold),

                instant(() -> gate.GateOpen()),
                waitMs(500),
                instant(() -> intake.ShooterIntake()),
                waitMs(1500),
                parallel(
                        instant(() -> {
                            gate.GateClose();
                            shooter.standbyShooter();
                            intake.StopIntake();
                        })
                ),

                parallel(
                        follow(follower, StartToFlower1()),
                        instant(() -> intake.StartIntake()),
                        instant(() -> ramp.DownPos())
                ),

                wiggle(),

                parallel(
                        follow(follower, Flower1ToStart()),
                        instant(() -> ramp.OpenPos())
                ),
                instant(() -> limelight.safetyTimer = 0),
                waitMs(500),
                conditional(limelight::HiveTipped,
                        sequential(
                                parallel(
                                        follow(follower, Shoot1ToShoot2IfTipped()),
                                        sequential(
                                                waitMs(1500),
                                                instant(() -> shooter.startShooter())
                                        )
                                ),

                                race(
                                        waitUntil(() -> orientate.Rotate(blueAlliance)),
                                        waitMs(1000)
                                ),

                                instant(() -> orientate.stopMotors()),
                                waitUntil(() -> shooter.currentVelo >= shooter.rpmThreshold),

                                instant(() -> gate.GateOpen()),
                                waitMs(500),
                                instant(() -> intake.ShooterIntake()),
                                waitMs(1500),
                                instant(() -> {
                                    gate.GateClose();
                                    shooter.standbyShooter();
                                    intake.StopIntake();
                                }),

                                parallel(
                                        follow(follower, TippedBackingUpFromShoot()),
                                        instant(() -> intake.StartIntake()),
                                        instant(() -> ramp.DownPos())
                                ),

                                follow(follower, RotateToFlower2()),
                                follow(follower, MoveInToFlower()),

                                wiggle(),
                                instant(() -> intake.StopIntake()),

                                follow(follower, TippedBackingUpFromFlower()),

                                parallel(
                                        follow(follower, TippedFlowerToShoot3()),
                                        instant(() -> shooter.startShooter())
                                ),

                                race(
                                        waitUntil(() -> orientate.Rotate(blueAlliance)),
                                        waitMs(1000)
                                ),

                                instant(() -> orientate.stopMotors()),
                                waitUntil(() -> shooter.currentVelo >= shooter.rpmThreshold),

                                instant(() -> gate.GateOpen()),
                                waitMs(500),
                                instant(() -> intake.ShooterIntake()),
                                waitMs(1500),
                                parallel(
                                        instant(() -> {
                                            shooter.stopShooter();
                                            intake.StopIntake();
                                            gate.GateClose();
                                        })
                                ),

                                follow(follower, TippedToPark())
                        ),

                        sequential(
                                parallel(
                                        instant(() -> shooter.startShooter()),
                                        race(
                                                waitUntil(() -> orientate.Rotate(blueAlliance)),
                                                waitMs(1000)
                                        )
                                ),

                                instant(() -> orientate.stopMotors()),
                                waitUntil(() -> shooter.currentVelo >= shooter.rpmThreshold),

                                instant(() -> gate.GateOpen()),
                                waitMs(500),
                                instant(() -> intake.ShooterIntake()),
                                waitMs(1500),
                                instant(() -> {
                                    gate.GateClose();
                                    shooter.standbyShooter();
                                    intake.StopIntake();
                                }),

                                parallel(
                                        follow(follower, Shoot1ToShoot2IfNotTipped()),
                                        instant(() -> ramp.DownPos()),
                                        instant(() -> intake.StartIntake())
                                ),

                                wiggle(),

                                parallel(
                                        follow(follower, BackingUp()),
                                        instant(() -> shooter.startShooter())
                                ),

                                follow(follower, ToShoot3()),

                                race(
                                        waitUntil(() -> orientate.Rotate(blueAlliance)),
                                        waitMs(1000)
                                ),

                                instant(() -> orientate.stopMotors()),
                                waitUntil(() -> shooter.currentVelo >= shooter.rpmThreshold),

                                instant(() -> gate.GateOpen()),
                                waitMs(500),
                                instant(() -> intake.ShooterIntake()),
                                waitMs(1500),
                                instant(() -> {
                                    shooter.standbyShooter();
                                    gate.GateClose();
                                    intake.StopIntake();
                                }),

                                follow(follower, NotTippedPark())
                        )
                )
        );
    }

    private Shooter shooter;
    private Intake intake;
    private FlowerRamp ramp;
    private TransferGate gate;
    private MechDrive drive;
    private AutonLimeLight limelight;
    private AutonAutoOrientate orientate;

    private boolean blueAlliance = true;
    private boolean redAlliance = false;

    private boolean DPU = false;

    @Override
    public void init() {
        Scheduler.reset();

        shooter = new Shooter(hardwareMap);
        intake = new Intake(hardwareMap);
        ramp = new FlowerRamp(hardwareMap);
        gate = new TransferGate(hardwareMap);
        drive = new MechDrive(hardwareMap);
        limelight = new AutonLimeLight(hardwareMap);
        orientate = new AutonAutoOrientate(hardwareMap);

        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        gate.GateClose();
        ramp.OpenPos();
        shooter.standbyShooter();
    }

    @Override
    public void start() {
        schedule(autoRoutine());
    }

    @Override
    public void loop() {
        follower.update();
        limelight.update();
        if (blueAlliance) limelight.BlueAuton();
        else limelight.RedAuton();
        limelight.HiveTimer();
        Scheduler.execute();
        if (wigglePower != 0) drive.wiggle(wigglePower);
        shooter.update();

        telemetry.addData("Alliance: ", blueAlliance ? "blue" : "red");

        telemetry.addData("x: ", limelight.botX());
        telemetry.addData("y: ", limelight.botY());
        telemetry.addData("Heading: ", limelight.botHeading());

        telemetry.addData("Pedro x: ", follower.pose().x());
        telemetry.addData("Pedro y: ", follower.pose().y());
        telemetry.addData("Pedro Heading: ", Math.toDegrees(follower.pose().heading()));

        telemetry.addData("Follow Mode", follower.mode());

        telemetry.addData("Target Visible", limelight.targetVisible);
        telemetry.addData("Target ID", blueAlliance ? limelight.blueID : limelight.redID);
        telemetry.addData("Target X Displacement", limelight.tx);

        telemetry.addData("Current Velocity: ", shooter.currentVelo);
        telemetry.addData("Target Velocity: ", shooter.sConfig.targetVelo);
        telemetry.addData("Velocity Threshold: ", shooter.rpmThreshold);

        telemetry.update();
    }

    @Override
    public void init_loop() {

        if (gamepad1.dpad_up && !DPU) {
            blueAlliance = !blueAlliance;
            redAlliance = !blueAlliance;
        }
        DPU = gamepad1.dpad_up;

        follower.update();
        limelight.update();

        if (blueAlliance) {
            limelight.BlueAuton();
        } else {
            limelight.RedAuton();
        }

        telemetry.addData("Alliance: ", blueAlliance ? "blue" : "red");

        telemetry.addData("x: ", limelight.botX());
        telemetry.addData("y: ", limelight.botY());
        telemetry.addData("Heading: ", limelight.botHeading());

        telemetry.addData("Pedro x: ", follower.pose().x());
        telemetry.addData("Pedro y: ", follower.pose().y());
        telemetry.addData("Pedro Heading: ", Math.toDegrees(follower.pose().heading()));

        telemetry.addData("Follow Mode", follower.mode());

        telemetry.addData("Target Visible", limelight.targetVisible);
        telemetry.addData("Target ID", blueAlliance ? limelight.blueID : limelight.redID);
        telemetry.addData("Target X Displacement", limelight.tx);

        telemetry.addData("Current Velocity: ", shooter.currentVelo);
        telemetry.addData("Target Velocity: ", shooter.sConfig.targetVelo);
        telemetry.addData("Velocity Threshold: ", shooter.rpmThreshold);

        telemetry.update();
    }

    @Override
    public void stop() {
        drive.wiggle(0);
        shooter.stopShooter();
        intake.StopIntake();
    }
}
