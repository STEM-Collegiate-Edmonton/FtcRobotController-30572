package org.firstinspires.ftc.teamcode.FORSYTH;

/** Starting values for driver controls, intake, and shooter settings. */
final class RobotTuning {
    // Shooter
    /** Pollen flywheel target in encoder ticks/s. Increase for a faster wheel or decrease for a slower wheel. */
    static final int POLLEN_VELOCITY = 1350;

    /** Logical servo position for pollen. Increasing it moves both servos toward their logical 1.0 endpoints. Decreasing it moves them toward 0.0. */
    static final double POLLEN_HEIGHT = 0.30;

    /** Nectar flywheel target in encoder ticks/s. Increase for a faster wheel or decrease for a slower wheel. */
    static final int NECTAR_VELOCITY = 1200;

    /** Logical servo position for nectar. Increasing it moves both servos toward their logical 1.0 endpoints. Decreasing it moves them toward 0.0. */
    static final double NECTAR_HEIGHT = 0.41;

    /** Logical resting position when the height mechanism is disengaged. Increasing it moves both servos toward 1.0. Decreasing it moves them toward 0.0. */
    static final double DISENGAGED_HEIGHT = 0.30;

    /** Allowed underspeed in ticks/s. Increasing it lets the feeder start further below the selected target. Decreasing it requires more speed. */
    static final int FLYWHEEL_BELOW_TARGET = 35;

    /** Allowed overspeed in ticks/s. Increasing it accepts more speed above the selected target. Decreasing it rejects more overspeed. */
    static final int FLYWHEEL_ABOVE_TARGET = 35;

    /** Continuous time in the ready speed window before feeding, in ms. Increasing it waits out more overshoot. Decreasing it lets shots start sooner. */
    static final double FLYWHEEL_READY_HOLD_MS = 100;

    /** Change to the target and both speed limits per D-pad tap, in encoder ticks/s. Increasing it gives bigger adjustments. Decreasing it gives finer adjustments. */
    static final int FLYWHEEL_STEP = 50;

    /** Minimum time to settle at pollen height, in ms. Increasing it gives the servos longer before feeding. Decreasing it allows feeding sooner if the flywheel is ready. */
    static final double POLLEN_HEIGHT_SETTLE_MS = 100;

    /** Minimum time to settle at nectar height, in ms. Increasing it gives the servos longer before feeding. Decreasing it allows feeding sooner if the flywheel is ready. */
    static final double HEIGHT_SETTLE_MS = 100;

    /** Fraction of the run's green peak that red or blue must exceed for nectar. Increasing it requires a stronger reading. Decreasing it detects weaker readings and can also classify more pollen or background as nectar. */
    static final double NECTAR_GREEN_PEAK_FRACTION = 0.30;

    /** Minimum normalized channel strength for a positive color read. Increasing it ignores more weak readings. Decreasing it accepts dimmer balls and more background readings. */
    static final double BALL_COLOR_MIN_SIGNAL = 0.01;

    /** Gamepad 2 trigger travel required to select a manual height. Increasing it requires a deeper press. Decreasing it selects the height sooner. */
    static final double HEIGHT_TRIGGER_THRESHOLD = 0.5;

    /** Trigger travel required for single-driver intake or shooting. Increasing it requires a deeper press. Decreasing it activates the control sooner. */
    static final double SINGLE_DRIVER_TRIGGER_THRESHOLD = 0.10;

    // Feeder
    /** Forward power for automatically staging a ball, from 0 to 1. Increasing it stages balls faster. Decreasing it stages them more gently, with 0 disabling automatic movement. */
    static final double FEED_AUTO_STAGE_POWER = 0.1;

    /** Maximum sensor-to-ball distance in mm for stopping the feeder. Increasing it stops the feeder for a ball farther away. Decreasing it requires the ball to come closer. */
    static final double FEED_STAGED_DISTANCE_MM = 40;

    /** Farthest gap where color alone can stage a ball, in mm. Increasing it accepts farther color readings. Decreasing it rejects more background. */
    static final double BALL_COLOR_MAX_DISTANCE_MM = 55;

    /** Approximate sensor gap separating the two ball sizes, in mm. Increasing it treats more close readings as nectar. Decreasing it favors pollen. */
    static final double BALL_SIZE_SPLIT_MM = 15;

    /** Distance on either side of the size split where color decides, in mm. Increasing it trusts color more often. Decreasing it trusts distance more often. */
    static final double BALL_SIZE_COLOR_BAND_MM = 5;

    /** Time to move a newly detected ball forward at staging p ower, in ms. Increasing it advances the ball farther. Decreasing it shortens the movement, with 0 disabling the pulse. */
    static final double FEED_STAGE_PULSE_MS = 250;

    /** Forward power for automatic and manual feeding. Increasing it advances the ball more strongly, up to 1.0. Decreasing it feeds more gently. */
    static final double FEED_FORWARD_POWER = 1.0;

    /** Reverse power for clearing the feeder. Increasing it toward zero weakens reverse feeding. Decreasing it toward -1.0 strengthens reverse feeding. */
    static final double FEED_REVERSE_POWER = -1.0;

    /** Automatic feeder run time per shot, in ms. Increasing it gives the feeder longer to advance the ball. Decreasing it stops the feeder sooner. */
    static final double FEED_PULSE_MS = 650;

    /** Time to hold pollen height and speed after feeding, in ms. Increasing it gives the ball longer to clear. Decreasing it allows the next height change sooner. */
    static final double POLLEN_POST_FEED_HOLD_MS = 600;

    /** Time to hold nectar height and speed after feeding, in ms. Increasing it gives the ball longer to clear. Decreasing it allows the next height change sooner. */
    static final double POST_FEED_HOLD_MS = 675;

    // Intake
    /** Forward power during an idle jog. Increasing it pulls balls harder. Decreasing it pulls more gently. */
    static final double INTAKE_IDLE_POWER = 0.35;

    /** Time the intake runs per idle jog, in ms. Increasing it runs the intake longer. Decreasing it shortens each jog. */
    static final double INTAKE_IDLE_PULSE_MS = 800;

    /** Time the intake rests before and between jogs, in ms. Increasing it makes jogs less frequent. Decreasing it makes them more frequent. */
    static final double INTAKE_IDLE_PAUSE_MS = 200;

    /** Single-driver forward intake power. Increasing it strengthens the pull up to 1.0. Decreasing it weakens the pull. */
    static final double INTAKE_FORWARD_POWER = 1.0;

    /** Single-driver reverse intake power. Increasing it toward zero weakens ejection. Decreasing it toward -1.0 strengthens ejection. */
    static final double INTAKE_REVERSE_POWER = -1.0;

    /** Scales the two-driver reverse trigger. Increasing the divisor weakens reverse power. Decreasing it strengthens reverse power. */
    static final double INTAKE_REVERSE_DIVISOR = 1.3;

    /** Utility class containing only constants. */
    private RobotTuning() {
    }
}
