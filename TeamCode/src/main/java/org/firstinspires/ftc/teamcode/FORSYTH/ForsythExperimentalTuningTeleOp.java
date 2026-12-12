package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/** Live tuning for experimental blue detection. */
@TeleOp(name = "MEET_2 Best Running Tuning", group = "MEET_2 Best Running")
public class ForsythExperimentalTuningTeleOp extends ForsythTuningTeleOp {
    /** @return the tuning profile shared by this mode and its tuner */
    @Override
    LiveTuning.Profile getTuningProfile() {
        return LiveTuning.Profile.EXPERIMENTAL;
    }

    /** Shows the idle intake toggle without using the menu's back button. */
    @Override
    void showControls() {
        super.showControls();
        telemetry.addLine("Gamepad 1 B toggles idle at main menu, goes back in submenus");
        telemetry.addLine("Gamepad 2 B toggles idle on any screen");
    }
}
