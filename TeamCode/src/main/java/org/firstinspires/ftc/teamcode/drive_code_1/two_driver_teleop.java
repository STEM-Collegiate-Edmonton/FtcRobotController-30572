package org.firstinspires.ftc.teamcode.drive_code_1;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import com.qualcomm.robotcore.util.ElapsedTime;

@TeleOp(name = "two driver teleop", group = "drive1")
public class two_driver_teleop extends OpMode {
    drivetrain drivetrain = null;
    intake intake = null;
    launcher launcher = null;
    //windmill windmill = null;
    midtake midtake = null;
    //underglow underglow = null;
    colour_sensor colour_sensor = null;
    NormalizedRGBA colours;
    boolean fire;
    boolean field_relative = true;
    boolean spin_up= false;
    ElapsedTime inputTimer = new ElapsedTime(ElapsedTime.Resolution.MILLISECONDS);
    ElapsedTime servoTimer = new ElapsedTime(ElapsedTime.Resolution.MILLISECONDS);
    public int SERVO_POSITION_DELAY_MS = 500; // Delay in ms to allow launcher servos to position before feeding

    enum FireState {
        IDLE,
        ACCELERATING,
        POSITIONING,
        FIRING
    }
    FireState fireState = FireState.IDLE;

    @Override
    public void init() {
        drivetrain = new drivetrain(hardwareMap);
        intake = new intake(hardwareMap);
        launcher = new launcher(hardwareMap);
        //windmill = new windmill(hardwareMap);
        midtake = new midtake(hardwareMap);
        //underglow = new underglow(hardwareMap);
        colour_sensor = new colour_sensor(hardwareMap);

        drivetrain.init();
        intake.init();
        launcher.init();
        //windmill.init();
        midtake.init();
        telemetry.addLine("Initialized");
        telemetry.addLine("Two Driver Teleop V2.0.2");
        telemetry.update();
        inputTimer.reset();
        servoTimer.reset();
    }

    @Override
    public void loop(){
        //underglow.update();
        telemetry.addLine("TeleOp active");
        if (field_relative) {
            telemetry.addLine("Field relative drive");
        } else {
            telemetry.addLine("Robot relative drive");
        }
        telemetry.addData("Axial", -gamepad1.left_stick_y);
        telemetry.addData("Lateral", gamepad1.left_stick_x);
        telemetry.addData("Yaw", gamepad1.right_stick_x);
        telemetry.addData("Intake", gamepad1.right_trigger - gamepad1.left_trigger / 1.15);
        if (field_relative) {
            drivetrain.fieldRelativeDrive(-gamepad1.left_stick_y, gamepad1.left_stick_x, -gamepad1.right_stick_x);
        } else {
            drivetrain.mecanumDrive(-gamepad1.left_stick_y, gamepad1.left_stick_x, -gamepad1.right_stick_x);
        }
        intake.set_power(gamepad1.right_trigger - gamepad1.left_trigger / 1.3);
        if (gamepad1.right_trigger == 0 && gamepad1.left_trigger == 0) {
            intake.set_power(0.4);
        }
        fire = gamepad2.b;
        telemetry.addLine("\nLauncher Data");
        if (gamepad1.xWasPressed() && gamepad1.left_bumper) {
            drivetrain.resetHeading();
        }
        if (gamepad1.x && gamepad1.right_bumper && !gamepad1.left_bumper && inputTimer.time() > 500) {
            inputTimer.reset();
            field_relative = !field_relative;
        }
        if (gamepad1.dpadUpWasPressed()) {
            launcher.position_test_up_right();
        }
        if (gamepad1.dpadDownWasPressed()) {
            launcher.position_test_down_right();
        }
        if (gamepad1.dpadLeftWasPressed()) {
            launcher.position_test_up_left();
        }
        if (gamepad1.dpadRightWasPressed()) {
            launcher.position_test_down_leftt();
        }
        if (gamepad2.dpad_up) {
            //windmill.set_power(-1);
            midtake.set_power(1);
        } else if (gamepad2.dpad_down) {
            //windmill.set_power(1);
            midtake.set_power(-1);
        } else {
            //windmill.set_power(0);
            midtake.set_power(0);
        }
        if (gamepad2.left_trigger > 0.5) {
            launcher.pollen();
        } else if (gamepad2.right_trigger > 0.5) {
            launcher.nectar();
        } else if (gamepad2.left_bumper) {
            launcher.disengaged();
        }
        if (gamepad2.dpadLeftWasPressed()) {
            launcher.set_target(launcher.LAUNCHER_TARGET_VELOCITY - 50, launcher.LAUNCHER_MIN_VELOCITY - 50, launcher.LAUNCHER_MAX_VELOCITY - 50);
        } else if (gamepad2.dpadRightWasPressed()) {
            launcher.set_target(launcher.LAUNCHER_TARGET_VELOCITY + 50, launcher.LAUNCHER_MIN_VELOCITY + 50, launcher.LAUNCHER_MAX_VELOCITY + 50);
        }

        if (gamepad2.yWasPressed()) {
            spin_up = !spin_up;
        }
        launcher.spin(spin_up || fire);

        if (fire) {
            switch (fireState) {
                case IDLE:
                    fireState = FireState.ACCELERATING;
                    servoTimer.reset();
                    break;

                case ACCELERATING:
                    midtake.set_power(0);
                    launcher.disengaged();
                    telemetry.addData("Status", "ACCELERATING");
                    if (launcher.get_velocity() > launcher.LAUNCHER_MIN_VELOCITY) {
                        fireState = FireState.POSITIONING;
                        servoTimer.reset();
                    }
                    break;

                case POSITIONING:
                    if (colour_sensor.guess_colour().equals("yellow")) {
                        launcher.pollen();
                    } else {
                        launcher.nectar();
                    }
                    midtake.set_power(0);
                    telemetry.addData("Status", "SERVO POSITIONING");
                    if (servoTimer.time() > SERVO_POSITION_DELAY_MS) {
                        fireState = FireState.FIRING;
                    }
                    break;

                case FIRING:
                    if (colour_sensor.guess_colour().equals("yellow")) {
                        launcher.pollen();
                    } else {
                        launcher.nectar();
                    }
                    midtake.set_power(1);
                    telemetry.addData("Status", "FIRING");
                    break;
            }
        } else {
            fireState = FireState.IDLE;
            servoTimer.reset();
            //windmill.set_power(0);
            midtake.set_power(0);
            launcher.disengaged();
            if (spin_up) {
                if (launcher.get_velocity() > launcher.LAUNCHER_MIN_VELOCITY && launcher.get_velocity() < launcher.LAUNCHER_MAX_VELOCITY) {
                    telemetry.addData("Status", "STANDBY");
                } else {
                    telemetry.addData("Status", "ACCELERATING");
                }
            } else {
                if (launcher.get_velocity() <= 5) {
                    telemetry.addData("Status", "STATIONARY");
                } else {
                    telemetry.addData("Status", "DECELERATING");
                }
            }
        }

        telemetry.addData("Target", launcher.LAUNCHER_TARGET_VELOCITY);
        telemetry.addData("Velocity", launcher.get_velocity());
        telemetry.addData("Detected colour", colour_sensor.guess_colour());
        telemetry.update();
    }
}
