package org.firstinspires.ftc.teamcode.FORSYTH;

/** Starting values for driver controls, ball detection, and shooter timing. */
final class RobotTuning {
    /** Intake jog settings. Idle starts with a pause, then alternates pulse and pause. */
    static final double INTAKE_IDLE_POWER = 0.25;
    static final double INTAKE_IDLE_PULSE_MS = 500;
    static final double INTAKE_IDLE_PAUSE_MS = 500;

    /** Divisor for the two-driver reverse intake trigger. */
    static final double INTAKE_REVERSE_DIVISOR = 1.3;

    /** Single-driver trigger threshold and full intake power commands. */
    static final double SINGLE_DRIVER_TRIGGER_THRESHOLD = 0.10;
    static final double INTAKE_FORWARD_POWER = 1.0;
    static final double INTAKE_REVERSE_POWER = -1.0;

    /** Flywheel speeds and adjustment step in encoder ticks per second. */
    static final int FLYWHEEL_TARGET = 1450;
    static final int FLYWHEEL_MIN = 1350;
    static final int FLYWHEEL_MAX = 1500;
    static final int FLYWHEEL_STEP = 50;

    /** Logical positions sent to both height servos. */
    static final double POLLEN_HEIGHT = 0.30;
    static final double NECTAR_HEIGHT = 0.39;
    static final double DISENGAGED_HEIGHT = 0.50;

    /** Yellow requires green to exceed both scaled color channels. */
    static final double GREEN_TO_BLUE_RATIO = 2.0;
    static final double GREEN_TO_RED_RATIO = 1.2;

    /** Normalized manual height trigger threshold and feeder powers. */
    static final double HEIGHT_TRIGGER_THRESHOLD = 0.5;
    static final double FEED_FORWARD_POWER = 1.0;
    static final double FEED_REVERSE_POWER = -1.0;

    /** Time for the height servos to reach the selected position before feeding. */
    static final double HEIGHT_SETTLE_MS = 200;
    /** Time to run the feeder for one ball. */
    static final double FEED_PULSE_MS = 200;
    /** Time to hold height and flywheel speed after the feeder stops. */
    static final double POST_FEED_HOLD_MS = 300;

    /** Utility class containing only constants. */
    private RobotTuning() {
    }
}
