//package org.firstinspires.ftc.teamcode.Testing;

//import com.acmerobotics.dashboard.FtcDashboard;
//import com.acmerobotics.dashboard.config.Config;
//import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
//import com.qualcomm.robotcore.eventloop.opmode.OpMode;
//import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

//import org.firstinspires.ftc.teamcode.Servo.TransferGate;
//import org.firstinspires.ftc.teamcode.Teleop.Subsystems.Shooter;

//@Config
//@TeleOp (name = "Shooter Test")
//public class ShooterteleopTest extends OpMode {

//    private Shooter shooter;
//    private TransferGate gate;

//    private boolean circle;
//    private boolean triangle;

//    @Override
//    public void init() {
//        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

//        shooter = new Shooter(hardwareMap);
//        gate = new TransferGate(hardwareMap);
//    }

//    @Override
//    public void loop() {
//        if (gamepad1.triangle && !triangle) {
//            shooter.stopShooter();
//        } else if (gamepad1.circle && !circle) {
//            if (shooter.isShooterRunning()) {
//                shooter.standbyShooter();
//            } else {
//                shooter.startShooter();
//            }
//        }
//        circle = gamepad1.circle;
//        triangle = gamepad1.triangle;

//        if (gamepad1.square) {
//            gate.GateClose();
//        }

//        if (gamepad1.cross) {
//            gate.GateOpen();
//        }

//        shooter.update();

//        telemetry.addData("Shooter running", shooter.isShooterRunning());
//        telemetry.addData("Motor power", shooter.commandedPower);
//        telemetry.addData("RPM", shooter.currentVelo);
//        telemetry.addData("Target Velo", Shooter.sConfig.targetVelo);
//        telemetry.addData("RPM Threshold", shooter.rpmThreshold);
//        telemetry.update();
//    }

//    @Override
//    public void stop() {
//        shooter.stopShooter();
//    }
//}
