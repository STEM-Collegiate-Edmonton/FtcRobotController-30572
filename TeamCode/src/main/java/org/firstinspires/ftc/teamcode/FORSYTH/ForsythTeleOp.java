package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import static org.firstinspires.ftc.teamcode.FORSYTH.LiveTuning.Setting.*;

/** Two-driver TeleOp with a timed, color-selected shooting sequence. */
@TeleOp(name = "MEET_2 Two Driver TeleOp", group = "MEET_2")
public class ForsythTeleOp extends ForsythDriverOpMode {
    private boolean fieldRelative = true;
    private boolean driveModeComboWasHeld;
    private boolean spinUp;

    /** Reads both controllers, updates the subsystems, and reports their current state. */
    @Override
    public void loop() {
        updateDriveMode();
        boolean manualIntake = gamepad1.right_trigger > 0 || gamepad1.left_trigger > 0;
        double intakePower = gamepad1.right_trigger
                - gamepad1.left_trigger / tuning.get(INTAKE_REVERSE_DIVISOR);
        driveAndIntake(fieldRelative, manualIntake, intakePower, gamepad2.b);

        if (gamepad2.yWasPressed()) {
            spinUp = !spinUp;
        }
        if (!shooter.isCommitted()) {
            if (gamepad2.dpadLeftWasPressed()) {
                flywheel.adjustTarget(-(int) tuning.get(FLYWHEEL_STEP));
            } else if (gamepad2.dpadRightWasPressed()) {
                flywheel.adjustTarget((int) tuning.get(FLYWHEEL_STEP));
            }
        }

        double manualFeed = 0;
        if (gamepad2.dpad_up) {
            manualFeed = tuning.get(FEED_FORWARD_POWER);
        } else if (gamepad2.dpad_down) {
            manualFeed = tuning.get(FEED_REVERSE_POWER);
        }

        ShooterHeight.Position manualHeight = null;
        if (gamepad2.left_trigger > tuning.get(HEIGHT_TRIGGER_THRESHOLD)) {
            manualHeight = ShooterHeight.Position.POLLEN;
        } else if (gamepad2.right_trigger > tuning.get(HEIGHT_TRIGGER_THRESHOLD)) {
            manualHeight = ShooterHeight.Position.NECTAR;
        }

        boolean manualFeedActive = gamepad2.dpad_up || gamepad2.dpad_down;
        double velocity = shooter.update(gamepad2.b, spinUp, manualFeedActive, manualFeed, manualHeight);
        showStatus(fieldRelative, gamepad2.b, spinUp, velocity);
    }

    /** Handles gamepad 1's yaw reset and drive mode controls. */
    private void updateDriveMode() {
        if (gamepad1.xWasPressed() && gamepad1.left_bumper) {
            drivetrain.resetHeading();
        }
        boolean driveModeCombo = gamepad1.x && gamepad1.right_bumper && !gamepad1.left_bumper;
        if (driveModeCombo && !driveModeComboWasHeld) {
            fieldRelative = !fieldRelative;
        }
        driveModeComboWasHeld = driveModeCombo;
    }

    /** Lists both drivers' bindings on the Driver Station. */
    @Override
    void showControls() {
        telemetry.addLine("=== DRIVER 1 | GAMEPAD 1 ===");
        telemetry.addLine("Left stick drive/strafe | Right stick rotate");
        telemetry.addLine("RT intake | LT reverse | RB+X drive mode | LB+X reset yaw");
        telemetry.addLine(getTuningProfile() == LiveTuning.Profile.EXPERIMENTAL
                ? "Gamepad 1 B toggles continuous idle and idle jog"
                : "Release intake triggers to jog");
        telemetry.addLine("=== DRIVER 2 | GAMEPAD 2 ===");
        telemetry.addLine("B hold to shoot | Y toggle flywheel spin-up");
        telemetry.addLine("D-pad up/down feeder | D-pad left/right flywheel speed");
        telemetry.addLine("LT pollen height | RT nectar height | Release for auto height");
    }
}
