//package org.firstinspires.ftc.teamcode.Teleop.Subsystems;
//
//import com.qualcomm.robotcore.hardware.DcMotor;
//import com.qualcomm.robotcore.hardware.DcMotorEx;
//import com.qualcomm.robotcore.hardware.HardwareMap;
//
//import org.firstinspires.ftc.teamcode.Vision.AutonLimeLight;
//import org.firstinspires.ftc.teamcode.Vision.LimeLightTracking;
//import org.firstinspires.ftc.teamcode.Vision.SimpleLimeLight;
//
//public class Turret {
//
//    public DcMotorEx turretMotor;
//
//    public LimeLightTracking gridLimeLight;
//    public SimpleLimeLight simpleLimeLight;
//    public AutonLimeLight autoLimeLight;
//
//    public double currentAngle, targetAngle, error, motorPower;
//
//    public double kP;
//
//    public Turret(HardwareMap hardwareMap) {
//        turretMotor = hardwareMap.get(DcMotorEx.class, "turretMotor");
//        turretMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
//
//        gridLimeLight = new LimeLightTracking(hardwareMap);
//        simpleLimeLight = new SimpleLimeLight(hardwareMap);
//        autoLimeLight = new AutonLimeLight(hardwareMap);
//    }
//
//    public void update() {
//
//    }
//    public double Error() {
//        return error = targetAngle - currentAngle;
//    }
//}
