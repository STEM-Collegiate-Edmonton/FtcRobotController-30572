package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import static org.firstinspires.ftc.teamcode.FORSYTH.LiveTuning.Setting.*;

/** Field-relative TeleOp for a single driver using gamepad 1. */
@TeleOp(name = "MEET_2 Single Driver TeleOp", group = "MEET_2")
public class ForsythSingleDriverTeleOp extends ForsythDriverOpMode {
    /** Reads gamepad 1 and gives eject controls priority over their forward counterparts. */
    @Override
    public void loop() {
        if (gamepad1.yWasPressed()) {
            drivetrain.resetHeading();
        }

        boolean intakeForward = gamepad1.left_trigger > tuning.get(SINGLE_DRIVER_TRIGGER_THRESHOLD);
        double intakePower = 0;
        if (gamepad1.left_bumper) {
            intakePower = tuning.get(INTAKE_REVERSE_POWER);
        } else if (intakeForward) {
            intakePower = tuning.get(INTAKE_FORWARD_POWER);
        }
        boolean fire = isFireRequested();
        driveAndIntake(true, gamepad1.left_bumper || intakeForward, intakePower,
                fire && !gamepad1.right_bumper);
        double velocity;
        if (gamepad1.right_bumper) {
            velocity = shooter.eject();
        } else {
            velocity = shooter.update(fire, false, false, 0, null);
        }
        showStatus(true, fire, false, velocity);
    }

    /** @return whether the single-driver shoot trigger is pressed */
    final boolean isFireRequested() {
        return gamepad1.right_trigger > tuning.get(SINGLE_DRIVER_TRIGGER_THRESHOLD);
    }

    /** Lists single-driver bindings on the Driver Station. */
    @Override
    void showControls() {
        telemetry.addLine("=== GAMEPAD 1 ===");
        telemetry.addLine("Left stick drive/strafe | Right stick rotate | Y reset yaw");
        telemetry.addLine(getTuningProfile() == LiveTuning.Profile.EXPERIMENTAL
                ? "LT full intake | LB reverse intake | RT agitates intake"
                : "LT full intake | LB reverse intake | Release to jog");
        telemetry.addLine("RT auto shoot | RB hold to cancel and reverse feeder");
    }
}
