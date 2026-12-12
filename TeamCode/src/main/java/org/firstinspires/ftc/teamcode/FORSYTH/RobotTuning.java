package org.firstinspires.ftc.teamcode.FORSYTH;

/** Starting values for driver controls, intake, and shooter settings. */
final class RobotTuning {
    /** Forward power during an idle jog. Increasing it pulls balls harder. Decreasing it pulls more gently. */
    static final double INTAKE_IDLE_POWER = 0.25;

    /** Time the intake runs per idle jog, in ms. Increasing it runs the intake longer. Decreasing it shortens each jog. */
    static final double INTAKE_IDLE_PULSE_MS = 500;

    /** Time the intake rests before and between jogs, in ms. Increasing it makes jogs less frequent. Decreasing it makes them more frequent. */
    static final double INTAKE_IDLE_PAUSE_MS = 500;

    /** Scales the two-driver reverse trigger. Increasing the divisor weakens reverse power. Decreasing it strengthens reverse power. */
    static final double INTAKE_REVERSE_DIVISOR = 1.3;

    /** Trigger travel required for single-driver intake or shooting. Increasing it requires a deeper press. Decreasing it activates the control sooner. */
    static final double SINGLE_DRIVER_TRIGGER_THRESHOLD = 0.10;

    /** Single-driver forward intake power. Increasing it strengthens the pull up to 1.0. Decreasing it weakens the pull. */
    static final double INTAKE_FORWARD_POWER = 1.0;

    /** Single-driver reverse intake power. Increasing it toward zero weakens ejection. Decreasing it toward -1.0 strengthens ejection. */
    static final double INTAKE_REVERSE_POWER = -1.0;

    /** Pollen flywheel target in encoder ticks/s. Increase for a faster wheel or decrease for a slower wheel. */
    static final int POLLEN_VELOCITY = 1350;

    /** Nectar flywheel target in encoder ticks/s. Increase for a faster wheel or decrease for a slower wheel. */
    static final int NECTAR_VELOCITY = 1300;

    /** Allowed underspeed in ticks/s. Increasing it lets the feeder start further below the selected target. Decreasing it requires more speed. */
    static final int FLYWHEEL_BELOW_TARGET = 25;

    /** Allowed overspeed in ticks/s. Increasing it accepts more speed above the selected target. Decreasing it rejects more overspeed. */
    static final int FLYWHEEL_ABOVE_TARGET = 25;

    /** Change to the target and both speed limits per D-pad tap, in encoder ticks/s. Increasing it gives bigger adjustments. Decreasing it gives finer adjustments. */
    static final int FLYWHEEL_STEP = 50;

    /** Logical servo position for pollen. Increasing it moves both servos toward their logical 1.0 endpoints. Decreasing it moves them toward 0.0. */
    static final double POLLEN_HEIGHT = 0.30;

    /** Logical servo position for nectar. Increasing it moves both servos toward their logical 1.0 endpoints. Decreasing it moves them toward 0.0. */
    static final double NECTAR_HEIGHT = 0.39;

    /** Logical resting position when the height mechanism is disengaged. Increasing it moves both servos toward 1.0. Decreasing it moves them toward 0.0. */
    static final double DISENGAGED_HEIGHT = 0.50;

    /** Fraction of the run's green peak that red or blue must exceed for nectar. Increasing it requires a stronger reading. Decreasing it detects weaker readings and can also classify more pollen or background as nectar. */
    static final double NECTAR_GREEN_PEAK_FRACTION = 0.30;

    /** Minimum normalized channel strength for a positive color read. Increasing it ignores more weak readings. Decreasing it accepts dimmer balls and more background readings. */
    static final double BALL_COLOR_MIN_SIGNAL = 0.01;

    /** Gamepad 2 trigger travel required to select a manual height. Increasing it requires a deeper press. Decreasing it selects the height sooner. */
    static final double HEIGHT_TRIGGER_THRESHOLD = 0.5;

    /** Forward power for automatic and manual feeding. Increasing it advances the ball more strongly, up to 1.0. Decreasing it feeds more gently. */
    static final double FEED_FORWARD_POWER = 1.0;

    /** Forward power for automatically staging a ball, from 0 to 1. Increasing it stages balls faster. Decreasing it stages them more gently, with 0 disabling automatic movement. */
    static final double FEED_AUTO_STAGE_POWER = 0.50;

    /** Reverse power for clearing the feeder. Increasing it toward zero weakens reverse feeding. Decreasing it toward -1.0 strengthens reverse feeding. */
    static final double FEED_REVERSE_POWER = -1.0;

    /** Minimum time to settle at nectar height, in ms. Increasing it gives the servos longer before feeding. Decreasing it allows feeding sooner if the flywheel is ready. */
    static final double HEIGHT_SETTLE_MS = 50;

    /** Minimum time to settle at pollen height, in ms. Increasing it gives the servos longer before feeding. Decreasing it allows feeding sooner if the flywheel is ready. */
    static final double POLLEN_HEIGHT_SETTLE_MS = 50;

    /** Automatic feeder run time per shot, in ms. Increasing it gives the feeder longer to advance the ball. Decreasing it stops the feeder sooner. */
    static final double FEED_PULSE_MS = 600;

    /** Time to hold nectar height and speed after feeding, in ms. Increasing it gives the ball longer to clear. Decreasing it allows the next height change sooner. */
    static final double POST_FEED_HOLD_MS = 500;

    /** Time to hold pollen height and speed after feeding, in ms. Increasing it gives the ball longer to clear. Decreasing it allows the next height change sooner. */
    static final double POLLEN_POST_FEED_HOLD_MS = 600;

    /** Utility class containing only constants. */
    private RobotTuning() {
    }
}
