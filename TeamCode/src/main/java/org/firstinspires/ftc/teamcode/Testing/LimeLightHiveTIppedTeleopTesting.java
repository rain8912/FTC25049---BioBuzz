//package org.firstinspires.ftc.teamcode.Testing;

//import com.qualcomm.robotcore.eventloop.opmode.OpMode;
//import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

//import org.firstinspires.ftc.teamcode.Testing.Subsystems.LimeLightHiveTippedTesting;

//@TeleOp (name = "Hive Tip Safety Check")
//public class LimeLightHiveTIppedTeleopTesting extends OpMode {

//    public LimeLightHiveTippedTesting limelightTipped;

//    @Override
//    public void init() {
//        limelightTipped = new LimeLightHiveTippedTesting(hardwareMap);
//    }

//    @Override
//    public void loop() {

//        limelightTipped.UpdateTarget();
//        limelightTipped.HiveTimer();

//        telemetry.addData("Target Visible", limelightTipped.targetVisible);
//        telemetry.addData("Tracking ID: ", "39");
//        telemetry.addData("X Displacement: ", limelightTipped.tx);

//        telemetry.addData("Hive Timer: ", limelightTipped.HiveTimer());
//        telemetry.addData("Hive Tipped: ", limelightTipped.HiveTipped());

//        telemetry.update();
//    }
//}
