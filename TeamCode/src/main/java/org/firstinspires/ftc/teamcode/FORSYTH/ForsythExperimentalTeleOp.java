package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/** Single-driver experimental blue detection. */
@TeleOp(name = "MEET_2 Best Running", group = "MEET_2 Best Running")
public class ForsythExperimentalTeleOp extends ForsythSingleDriverTeleOp {
    /** @return the tuning profile shared by this mode and its tuner */
    @Override
    LiveTuning.Profile getTuningProfile() {
        return LiveTuning.Profile.EXPERIMENTAL;
    }

    /** Shows the idle intake toggle alongside the single-driver controls. */
    @Override
    void showControls() {
        super.showControls();
        telemetry.addLine("B toggles continuous idle and idle jog");
    }
}
