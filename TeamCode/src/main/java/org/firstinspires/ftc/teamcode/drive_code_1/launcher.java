package org.firstinspires.ftc.teamcode.drive_code_1;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class launcher {
    public int LAUNCHER_TARGET_VELOCITY = 1350; //2678 RPM
    public int LAUNCHER_MIN_VELOCITY = 1300; //2571 RPM
    public int LAUNCHER_MAX_VELOCITY = 1400;
    private DcMotorEx launcher = null;
    private Servo rightLauncherServo = null;
    private Servo leftLauncherServo = null;

    public void init() {
        launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rightLauncherServo.setPosition(0);
        leftLauncherServo.setPosition(1);
        leftLauncherServo.setDirection(Servo.Direction.REVERSE);
    }

    public void set_velocity(double velocity) {
        launcher.setVelocity(velocity);
    }

    public boolean spin(boolean accelerate) {
        if (accelerate) {
            launcher.setVelocity(LAUNCHER_TARGET_VELOCITY);
        } else {
            launcher.setVelocity(0);
        }
        return (launcher.getVelocity() > LAUNCHER_MIN_VELOCITY || launcher.getVelocity() < LAUNCHER_MAX_VELOCITY);
    }

    public double get_velocity() {
        return (launcher.getVelocity());
    }

    public void set_target(int targ, int min, int max) {
        LAUNCHER_TARGET_VELOCITY = targ;
        LAUNCHER_MIN_VELOCITY = min;
        LAUNCHER_MAX_VELOCITY = max;
    }

    public void postion_test(double position) {
        rightLauncherServo.setPosition(position);
        leftLauncherServo.setPosition(position);
    }

    public launcher(HardwareMap hardwareMap) {
        launcher = hardwareMap.get(DcMotorEx.class, "launcher");
        rightLauncherServo = hardwareMap.get(Servo.class, "rightLauncherServo");
        leftLauncherServo = hardwareMap.get(Servo.class, "leftLauncherServo");
        launcher.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
    }
}
