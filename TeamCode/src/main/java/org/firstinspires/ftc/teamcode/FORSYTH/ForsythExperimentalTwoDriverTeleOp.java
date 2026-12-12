package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/** Two-driver experimental blue detection. */
@TeleOp(name = "MEET_2 Best Running Two Driver", group = "MEET_2 Best Running")
public class ForsythExperimentalTwoDriverTeleOp extends ForsythTeleOp {
    /** @return the tuning profile shared by this mode and its tuner */
    @Override
    LiveTuning.Profile getTuningProfile() {
        return LiveTuning.Profile.EXPERIMENTAL;
    }
}
