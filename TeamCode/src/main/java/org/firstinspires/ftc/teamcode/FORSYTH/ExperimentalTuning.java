package org.firstinspires.ftc.teamcode.FORSYTH;

import static org.firstinspires.ftc.teamcode.FORSYTH.LiveTuning.Setting.*;

/** Experimental defaults and high-throughput overrides for the regular RobotTuning settings. */
final class ExperimentalTuning {
    /** Lower values accept weaker blue readings relative to the green peak. */
    static final double BLUE_GREEN_PEAK_FRACTION = 0.15;

    /** Lower values accept blue readings closer in strength to red. */
    static final double BLUE_RED_RATIO = 1.10;

    /** Continuous forward intake power in high-throughput mode. */
    static final double HIGH_IDLE_POWER = 0.75;

    /** Forward DC motor power while jostling during shooting. */
    static final double AGITATION_FORWARD_POWER = 0.33;

    /** Magnitude of reverse DC motor power while jostling during shooting. */
    static final double AGITATION_REVERSE_POWER = 0.66;

    /** Time in reverse per jostle cycle, in ms. The forward leg lasts three times as long. */
    static final double AGITATION_REVERSE_MS = 150;

    /** Holds starting settings for the experimental OpModes. */
    private ExperimentalTuning() {
    }

    /** @param tuning experimental settings to populate */
    static void applyDefaults(LiveTuning tuning) {
        tuning.set(FLYWHEEL_READY_HOLD_MS, 75);
        tuning.set(POLLEN_HEIGHT_SETTLE_MS, 75);
        tuning.set(HEIGHT_SETTLE_MS, 75);
        tuning.set(FEED_AUTO_STAGE_POWER, 0.25);
        tuning.set(FEED_STAGE_PULSE_MS, 125);
        tuning.set(FEED_PULSE_MS, 400);
        tuning.set(POLLEN_POST_FEED_HOLD_MS, 225);
        tuning.set(POST_FEED_HOLD_MS, 225);
    }
}
