package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/** Field-relative TeleOp for a single driver using gamepad 1. */
@TeleOp(name = "FORSYTH Single Driver TeleOp", group = "FORSYTH")
public class ForsythSingleDriverTeleOp extends ForsythDriverOpMode {
    /** Reads gamepad 1 and gives eject controls priority over their forward counterparts. */
    @Override
    public void loop() {
        if (gamepad1.yWasPressed()) {
            drivetrain.resetHeading();
        }

        boolean intakeForward = gamepad1.left_trigger > RobotTuning.SINGLE_DRIVER_TRIGGER_THRESHOLD;
        double intakePower = 0;
        if (gamepad1.left_bumper) {
            intakePower = RobotTuning.INTAKE_REVERSE_POWER;
        } else if (intakeForward) {
            intakePower = RobotTuning.INTAKE_FORWARD_POWER;
        }
        driveAndIntake(true, gamepad1.left_bumper || intakeForward, intakePower);

        boolean fire = isFireRequested();
        double velocity;
        if (gamepad1.right_bumper) {
            velocity = shooter.eject();
        } else {
            velocity = shooter.update(fire, false, 0, ShooterHeight.Position.DISENGAGED);
        }
        showStatus(true, fire, false, velocity);
    }

    /** @return whether the single-driver shoot trigger is pressed */
    final boolean isFireRequested() {
        return gamepad1.right_trigger > RobotTuning.SINGLE_DRIVER_TRIGGER_THRESHOLD;
    }

    /** Lists single-driver bindings on the Driver Station. */
    @Override
    void showControls() {
        telemetry.addLine("=== GAMEPAD 1 ===");
        telemetry.addLine("Left stick drive/strafe | Right stick rotate | Y reset yaw");
        telemetry.addLine("LT full intake | LB reverse intake | Release to jog");
        telemetry.addLine("RT auto shoot | RB hold to cancel and reverse feeder");
    }
}
