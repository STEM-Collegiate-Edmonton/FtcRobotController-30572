package org.firstinspires.ftc.teamcode.drive_code_1.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.drive_code_1.drivetrain;

@Autonomous(name="auto3CAL", group="auto3")
public class auto_3CAL extends OpMode {
    drivetrain drivetrain = null;
    int[] steps = {1000, 250, 1000};
    int selected = 0;
    private void pause(double time) {
        ElapsedTime timer = new ElapsedTime();
        timer.reset();
        while (timer.time() < time) {
            telemetry.addData("Time remaining", timer.time());
            telemetry.update();
        }
    }
    public void init() {
        drivetrain = new drivetrain(hardwareMap);
        drivetrain.init();
    }

    public void init_loop() {
        telemetry.addLine("Hardware Initialized");
        telemetry.addLine("3-Point Timed Autonomous V1CAL");
        telemetry.addLine("WARNING: DO NOT USE AT COMPETITION");
        telemetry.addLine("Dpad L/R - Select value");
        telemetry.addLine("Dpad Up/Down - Adjust value");
        telemetry.addLine("A - Finish initialization");
        if (selected == 0) {
            telemetry.addLine("           VVV");
            telemetry.addLine("Forward   Rotate   Strafe");
        }
        if (selected == 1) {
            telemetry.addLine("           VVV");
            telemetry.addLine("Rotate    Strafe   Forward");
        }
        if (selected == 2) {
            telemetry.addLine("           VVV");
            telemetry.addLine("Strafe    Forward   Rotate");
        }
        telemetry.addLine(Integer.toString(steps[selected]));
        telemetry.update();
        if (gamepad1.dpadLeftWasPressed()) {
            selected -= 1;
        } else if (gamepad1.dpadRightWasPressed()) {
            selected += 1;
        }
        if (selected < 0) {selected = 2;}
        if (selected > 2) {selected = 0;}
        if (gamepad1.dpadUpWasPressed()) {
            steps[selected] += 50;
        } else if (gamepad1.dpadDownWasPressed()) {
            steps[selected] -= 50;
        }
        if (gamepad1.a) {
            while (true) {
                telemetry.addLine("Hardware Initialized");
                telemetry.addLine("Timing Initialized");
                telemetry.addData("Forward:", steps[0]);
                telemetry.addData("Rotate:", steps[1]);
                telemetry.addData("Strafe:", steps[2]);
                telemetry.addLine("3-Point Timed Autonomous V1CAL");
                telemetry.addLine("Ready to start");
                telemetry.update();
            }
        }
    }

    public void start() {
        telemetry.addLine("Auto started");
        telemetry.update();
        drivetrain.mecanumDrive(1, 0, 0);
        pause(steps[0]);
        drivetrain.mecanumDrive(0, 0, 1);
        pause(steps[1]);
        drivetrain.mecanumDrive(0, 1, 0);
        pause(steps[2]);
        drivetrain.mecanumDrive(0, 0, 0);
        telemetry.addLine("Auto complete");
        telemetry.update();
    }
    public void loop() {}
}
