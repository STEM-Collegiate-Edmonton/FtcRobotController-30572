package org.firstinspires.ftc.teamcode.drive_code_1;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class launcher {
    public int LAUNCHER_TARGET_VELOCITY = 1250; //2678 RPM
    public int LAUNCHER_MIN_VELOCITY = 1200; //2571 RPM
    public int LAUNCHER_MAX_VELOCITY = 1300;
    public double position_right = 0.5;
    public double position_left = 0.5;
    public double position_nectar = 0.39;
    public double position_pollen = 0.28;
    public double position_disengaged = 0.5;
    private DcMotorEx launcher = null;
    private Servo rightLauncherServo = null;
    private Servo leftLauncherServo = null;

    public void init() {
        launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        leftLauncherServo.setDirection(Servo.Direction.REVERSE);
        rightLauncherServo.setPosition(position_disengaged);
        leftLauncherServo.setPosition(position_disengaged);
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

    public void disengaged() {
        leftLauncherServo.setPosition(position_disengaged);
        rightLauncherServo.setPosition(position_disengaged);
    }

    public void position_test_up_right() {
        position_right += 0.01;
        rightLauncherServo.setPosition(position_right);
    }

    public void position_test_down_right() {
        position_right -= 0.01;
        rightLauncherServo.setPosition(position_right);
    }

    public void position_test_up_left() {
        position_left -= 0.01;
        leftLauncherServo.setPosition(position_left);
    }

    public void position_test_down_leftt() {
        position_left += 0.01;
        leftLauncherServo.setPosition(position_left);
    }

    public void nectar() {
        rightLauncherServo.setPosition(position_nectar);
        leftLauncherServo.setPosition(position_nectar);
    }

    public void pollen() {
        rightLauncherServo.setPosition(position_pollen);
        leftLauncherServo.setPosition(position_pollen);
    }

    public double telemetry_position_right() {
        return (rightLauncherServo.getPosition());
    }

    public double telemetry_position_left() {
        return (leftLauncherServo.getPosition());
    }

    public launcher(HardwareMap hardwareMap) {
        launcher = hardwareMap.get(DcMotorEx.class, "launcher");
        rightLauncherServo = hardwareMap.get(Servo.class, "rightLauncherServo");
        leftLauncherServo = hardwareMap.get(Servo.class, "leftLauncherServo");
        launcher.setDirection(DcMotorEx.Direction.REVERSE);
        launcher.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
    }
}
