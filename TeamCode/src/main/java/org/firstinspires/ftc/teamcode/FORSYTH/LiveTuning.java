package org.firstinspires.ftc.teamcode.FORSYTH;

import java.util.EnumMap;

/** Per-OpMode tuning values initialized from RobotTuning each time INIT is pressed. */
final class LiveTuning {
    /** Selects an isolated set of starting values for each OpMode. */
    enum Profile { STANDARD, EXPERIMENTAL }

    /** Editable settings with their starting values, menu increments, and lower and upper bounds. */
    enum Setting {
        POLLEN_VELOCITY("Pollen Speed", RobotTuning.POLLEN_VELOCITY, 25, 1, Integer.MAX_VALUE),
        POLLEN_HEIGHT("Pollen Height", RobotTuning.POLLEN_HEIGHT, 0.01, 0, 1),
        NECTAR_VELOCITY("Nectar Speed", RobotTuning.NECTAR_VELOCITY, 25, 1, Integer.MAX_VALUE),
        NECTAR_HEIGHT("Nectar Height", RobotTuning.NECTAR_HEIGHT, 0.01, 0, 1),
        DISENGAGED_HEIGHT("Disengaged Height", RobotTuning.DISENGAGED_HEIGHT, 0.01, 0, 1),
        FLYWHEEL_BELOW_TARGET("Allowed Underspeed", RobotTuning.FLYWHEEL_BELOW_TARGET, 10, 0, Integer.MAX_VALUE),
        FLYWHEEL_ABOVE_TARGET("Allowed Overspeed", RobotTuning.FLYWHEEL_ABOVE_TARGET, 10, 0, Integer.MAX_VALUE),
        FLYWHEEL_READY_HOLD_MS("Flywheel Ready Hold (ms)", RobotTuning.FLYWHEEL_READY_HOLD_MS,
                25, 0, Integer.MAX_VALUE),
        FLYWHEEL_STEP("Speed Adjustment Step", RobotTuning.FLYWHEEL_STEP, 25, 1, Integer.MAX_VALUE),
        POLLEN_HEIGHT_SETTLE_MS("Pollen Settle (ms)", RobotTuning.POLLEN_HEIGHT_SETTLE_MS, 25, 0, Integer.MAX_VALUE),
        HEIGHT_SETTLE_MS("Nectar Settle (ms)", RobotTuning.HEIGHT_SETTLE_MS, 25, 0, Integer.MAX_VALUE),
        NECTAR_GREEN_PEAK_FRACTION("Nectar Green Peak Fraction",
                RobotTuning.NECTAR_GREEN_PEAK_FRACTION, 0.05, 0.05, 1),
        BALL_COLOR_MIN_SIGNAL("Ball Color Minimum Signal",
                RobotTuning.BALL_COLOR_MIN_SIGNAL, 0.01, 0, 1),
        HEIGHT_TRIGGER_THRESHOLD("Manual Height Trigger Threshold", RobotTuning.HEIGHT_TRIGGER_THRESHOLD, 0.05, 0, 1),
        SINGLE_DRIVER_TRIGGER_THRESHOLD("Single-Driver Trigger Threshold", RobotTuning.SINGLE_DRIVER_TRIGGER_THRESHOLD, 0.05, 0, 1),

        FEED_AUTO_STAGE_POWER("Auto Stage Power", RobotTuning.FEED_AUTO_STAGE_POWER, 0.05, 0, 1),
        FEED_STAGED_DISTANCE_MM("Staged Ball Distance (mm)", RobotTuning.FEED_STAGED_DISTANCE_MM,
                5, 5, 150),
        BALL_COLOR_MAX_DISTANCE_MM("Color Detection Range (mm)", RobotTuning.BALL_COLOR_MAX_DISTANCE_MM,
                5, 5, 150),
        BALL_SIZE_SPLIT_MM("Ball Size Split (mm)", RobotTuning.BALL_SIZE_SPLIT_MM, 1, 1, 150),
        BALL_SIZE_COLOR_BAND_MM("Ball Size Color Band (mm)", RobotTuning.BALL_SIZE_COLOR_BAND_MM,
                1, 0, 50),
        FEED_STAGE_PULSE_MS("Staged Ball Pulse (ms)", RobotTuning.FEED_STAGE_PULSE_MS, 25, 0, Integer.MAX_VALUE),
        FEED_FORWARD_POWER("Feed Forward Power", RobotTuning.FEED_FORWARD_POWER, 0.05, 0, 1),
        FEED_REVERSE_POWER("Feed Reverse Power", RobotTuning.FEED_REVERSE_POWER, 0.05, -1, 0),
        FEED_PULSE_MS("Feed Pulse (ms)", RobotTuning.FEED_PULSE_MS, 25, 25, Integer.MAX_VALUE),
        POLLEN_POST_FEED_HOLD_MS("Pollen Hold (ms)", RobotTuning.POLLEN_POST_FEED_HOLD_MS, 25, 0, Integer.MAX_VALUE),
        POST_FEED_HOLD_MS("Nectar Hold (ms)", RobotTuning.POST_FEED_HOLD_MS, 25, 0, Integer.MAX_VALUE),

        INTAKE_IDLE_POWER("Idle Jog Power", RobotTuning.INTAKE_IDLE_POWER, 0.05, 0, 1),
        INTAKE_IDLE_PULSE_MS("Idle Jog Pulse (ms)", RobotTuning.INTAKE_IDLE_PULSE_MS, 25, 0, Integer.MAX_VALUE),
        INTAKE_IDLE_PAUSE_MS("Idle Jog Pause (ms)", RobotTuning.INTAKE_IDLE_PAUSE_MS, 25, 0, Integer.MAX_VALUE),
        INTAKE_FORWARD_POWER("Manual Intake Forward Power", RobotTuning.INTAKE_FORWARD_POWER, 0.05, 0, 1),
        INTAKE_REVERSE_POWER("Manual Intake Reverse Power", RobotTuning.INTAKE_REVERSE_POWER, 0.05, -1, 0),
        INTAKE_REVERSE_DIVISOR("Two-Driver Reverse Divisor", RobotTuning.INTAKE_REVERSE_DIVISOR, 0.05, 1, Integer.MAX_VALUE),

        BLUE_GREEN_PEAK_FRACTION("Blue Green Peak Fraction",
                ExperimentalTuning.BLUE_GREEN_PEAK_FRACTION, 0.05, 0.05, 1),
        BLUE_RED_RATIO("Blue to Red Ratio", ExperimentalTuning.BLUE_RED_RATIO, 0.05, 1, 3),
        HIGH_IDLE_POWER("Continuous Idle Intake Power", ExperimentalTuning.HIGH_IDLE_POWER, 0.05, 0, 1),
        AGITATION_FORWARD_POWER("Intake Jostle Forward Power",
                ExperimentalTuning.AGITATION_FORWARD_POWER, 0.01, 0, 1),
        AGITATION_REVERSE_POWER("Intake Jostle Reverse Power",
                ExperimentalTuning.AGITATION_REVERSE_POWER, 0.01, 0, 1),
        AGITATION_REVERSE_MS("Intake Jostle Reverse (ms)",
                ExperimentalTuning.AGITATION_REVERSE_MS, 10, 10, 1000);


        final String label;
        private final double initial;
        final double step;
        private final double min;
        private final double max;

        /**
         * Defines one editable setting.
         *
         * @param label name shown in the tuning menu
         * @param initial starting value from source
         * @param step amount added or subtracted per menu tap
         * @param min lowest menu value
         * @param max highest menu value
         */
        Setting(String label, double initial, double step, double min, double max) {
            this.label = label;
            this.initial = initial;
            this.step = step;
            this.min = min;
            this.max = max;
        }

        /**
         * Moves a draft value one step and keeps it within this setting's bounds.
         *
         * @param value current draft
         * @param direction 1 to increase or -1 to decrease
         * @return new draft value
         */
        double stepFrom(double value, int direction) {
            double rounded = Math.round((value + direction * step) * 100.0) / 100.0;
            return Math.max(min, Math.min(max, rounded));
        }
    }

    private final EnumMap<Setting, Double> edits = new EnumMap<>(Setting.class);
    final Profile profile;

    /** @param profile starting configuration to load for this run */
    LiveTuning(Profile profile) {
        this.profile = profile;
        if (profile == Profile.EXPERIMENTAL) {
            ExperimentalTuning.applyDefaults(this);
        }
    }

    /**
     * Returns the current value for this OpMode.
     *
     * @param setting value to look up
     * @return edited value or source default
     */
    double get(Setting setting) {
        return edits.getOrDefault(setting, setting.initial);
    }

    /**
     * Applies a draft value after the driver confirms it.
     *
     * @param setting setting to edit
     * @param value draft to apply
     */
    void set(Setting setting, double value) {
        edits.put(setting, value);
    }
}
