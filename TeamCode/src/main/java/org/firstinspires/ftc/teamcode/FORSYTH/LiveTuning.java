package org.firstinspires.ftc.teamcode.FORSYTH;

import java.util.EnumMap;

/** Per-OpMode tuning values initialized from RobotTuning each time INIT is pressed. */
final class LiveTuning {
    /** Editable settings with their starting values, menu increments, and lower and upper bounds. */
    enum Setting {
        POLLEN_VELOCITY(RobotTuning.POLLEN_VELOCITY, 25, 1, Integer.MAX_VALUE),
        NECTAR_VELOCITY(RobotTuning.NECTAR_VELOCITY, 25, 1, Integer.MAX_VALUE),
        FLYWHEEL_BELOW_TARGET(RobotTuning.FLYWHEEL_BELOW_TARGET, 10, 0, Integer.MAX_VALUE),
        FLYWHEEL_ABOVE_TARGET(RobotTuning.FLYWHEEL_ABOVE_TARGET, 10, 0, Integer.MAX_VALUE),
        POLLEN_HEIGHT(RobotTuning.POLLEN_HEIGHT, 0.01, 0, 1),
        NECTAR_HEIGHT(RobotTuning.NECTAR_HEIGHT, 0.01, 0, 1),
        DISENGAGED_HEIGHT(RobotTuning.DISENGAGED_HEIGHT, 0.01, 0, 1),
        HEIGHT_SETTLE_MS(RobotTuning.HEIGHT_SETTLE_MS, 25, 0, Integer.MAX_VALUE),
        POLLEN_HEIGHT_SETTLE_MS(RobotTuning.POLLEN_HEIGHT_SETTLE_MS, 25, 0, Integer.MAX_VALUE),
        FEED_PULSE_MS(RobotTuning.FEED_PULSE_MS, 25, 25, Integer.MAX_VALUE),
        POST_FEED_HOLD_MS(RobotTuning.POST_FEED_HOLD_MS, 25, 0, Integer.MAX_VALUE),
        POLLEN_POST_FEED_HOLD_MS(RobotTuning.POLLEN_POST_FEED_HOLD_MS, 25, 0, Integer.MAX_VALUE),
        FEED_FORWARD_POWER(RobotTuning.FEED_FORWARD_POWER, 0.05, 0, 1),
        FEED_REVERSE_POWER(RobotTuning.FEED_REVERSE_POWER, 0.05, -1, 0),
        INTAKE_IDLE_POWER(RobotTuning.INTAKE_IDLE_POWER, 0.05, 0, 1),
        INTAKE_IDLE_PULSE_MS(RobotTuning.INTAKE_IDLE_PULSE_MS, 25, 0, Integer.MAX_VALUE),
        INTAKE_IDLE_PAUSE_MS(RobotTuning.INTAKE_IDLE_PAUSE_MS, 25, 0, Integer.MAX_VALUE);

        private final double initial;
        final double step;
        private final double min;
        private final double max;

        /**
         * Defines one editable setting.
         *
         * @param initial starting value from source
         * @param step amount added or subtracted per menu tap
         * @param min lowest menu value
         * @param max highest menu value
         */
        Setting(double initial, double step, double min, double max) {
            this.initial = initial;
            this.step = step;
            this.min = min;
            this.max = max;
        }
    }

    private final EnumMap<Setting, Double> edits = new EnumMap<>(Setting.class);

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
     * Moves a value by one menu step.
     *
     * @param setting setting to edit
     * @param increase whether to add or subtract the step
     */
    void adjust(Setting setting, boolean increase) {
        double value = get(setting) + (increase ? setting.step : -setting.step);
        double rounded = Math.round(value * 100.0) / 100.0;
        edits.put(setting, Math.max(setting.min, Math.min(setting.max, rounded)));
    }
}
