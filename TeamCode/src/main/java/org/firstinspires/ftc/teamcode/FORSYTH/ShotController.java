package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import com.qualcomm.robotcore.util.ElapsedTime;

/** Coordinates one ball at a time while the TeleOp loop continues running. */
final class ShotController {
    /** Phases shown in Driver Station telemetry. */
    enum Phase {
        /** Manual controls are available. */
        IDLE,
        /** The flywheel is building or recovering speed before a color reading. */
        WAITING_FOR_SPEED,
        /** The selected height is locked while the servos move or speed recovers. */
        SETTING_HEIGHT,
        /** The feeder is advancing the ball. */
        FEEDING,
        /** The flywheel and height stay commanded while the ball clears the launcher. */
        HOLDING_HEIGHT,
        /** The driver has cancelled the shot and is reversing the feeder. */
        EJECTING
    }

    private final Flywheel flywheel;
    private final Feeder feeder;
    private final ShooterHeight height;
    private final BallColorSensor sensor;
    private final ElapsedTime phaseTimer = new ElapsedTime();
    private Phase phase = Phase.IDLE;
    private double feedPower;
    private ShooterHeight.Position lastBallHeight;

    /**
     * Connects the subsystems that work together during a shot.
     *
     * @param flywheel launcher motor
     * @param feeder midtake servos
     * @param height launcher height servos
     * @param sensor color sensor above the feeder
     */
    ShotController(Flywheel flywheel, Feeder feeder, ShooterHeight height, BallColorSensor sensor) {
        this.flywheel = flywheel;
        this.feeder = feeder;
        this.height = height;
        this.sensor = sensor;
    }

    /**
     * Advances the sequence and sends commands for this TeleOp loop.
     * Releasing fire cancels preparation. Once feeding begins, the pulse and hold finish.
     *
     * @param fire whether the driver is requesting a shot
     * @param spinUp whether the driver wants the flywheel running between shots
     * @param manualFeed requested feeder power when no automatic shot is active
     * @param manualHeight requested height when no automatic shot is active
     * @return measured flywheel velocity used for this update, in ticks per second
     */
    double update(boolean fire, boolean spinUp, double manualFeed,
                  ShooterHeight.Position manualHeight) {
        advanceTimedPhases();
        if (!isCommitted()) {
            if (!fire && phase != Phase.IDLE) {
                enterPhase(Phase.IDLE);
            } else if (fire && phase == Phase.IDLE) {
                enterPhase(Phase.WAITING_FOR_SPEED);
            }
        }

        flywheel.spin(spinUp || fire || isCommitted());
        double velocity = flywheel.getVelocity();
        boolean ready = flywheel.isReady(velocity);
        feedPower = 0;

        switch (phase) {
            case IDLE:
                height.setPosition(manualHeight);
                feedPower = manualFeed;
                break;
            case WAITING_FOR_SPEED:
                if (ready) {
                    // Command the height once. The ball will leave the sensor during feeding.
                    lastBallHeight = sensor.readBallHeight();
                    height.setPosition(lastBallHeight);
                    enterPhase(Phase.SETTING_HEIGHT);
                }
                break;
            case SETTING_HEIGHT:
                if (ready && phaseTimer.milliseconds() >= RobotTuning.HEIGHT_SETTLE_MS) {
                    enterPhase(Phase.FEEDING);
                    feedPower = RobotTuning.FEED_FORWARD_POWER;
                }
                break;
            case FEEDING:
                feedPower = RobotTuning.FEED_FORWARD_POWER;
                break;
            case HOLDING_HEIGHT:
            case EJECTING:
                break;
        }

        feeder.setPower(feedPower);
        return velocity;
    }

    /**
     * Immediately cancels the shot, disengages the height, and reverses the feeder.
     * Call every loop while the driver holds the eject control.
     *
     * @return measured flywheel velocity in ticks per second
     */
    double eject() {
        if (phase != Phase.EJECTING) {
            enterPhase(Phase.EJECTING);
        }
        flywheel.spin(false);
        height.setPosition(ShooterHeight.Position.DISENGAGED);
        feedPower = RobotTuning.FEED_REVERSE_POWER;
        feeder.setPower(feedPower);
        return flywheel.getVelocity();
    }

    /** @return the most recent feeder power command */
    double getFeedPower() {
        return feedPower;
    }

    /** @return the height selected by the most recent shot sample, or null before sampling */
    ShooterHeight.Position getLastBallHeight() {
        return lastBallHeight;
    }

    /** @return normalized RGB from the most recent shot sample, or null before sampling */
    NormalizedRGBA getLastBallColor() {
        return sensor.getLastColor();
    }

    /** @return elapsed milliseconds in the current phase */
    double getPhaseMilliseconds() {
        return phaseTimer.milliseconds();
    }

    /** Stops the feeder at the end of its pulse and times the hold from that transition. */
    private void advanceTimedPhases() {
        if (phase == Phase.EJECTING) {
            enterPhase(Phase.IDLE);
        } else if (phase == Phase.FEEDING && phaseTimer.milliseconds() >= RobotTuning.FEED_PULSE_MS) {
            enterPhase(Phase.HOLDING_HEIGHT);
        } else if (phase == Phase.HOLDING_HEIGHT
                && phaseTimer.milliseconds() >= RobotTuning.POST_FEED_HOLD_MS) {
            enterPhase(Phase.IDLE);
        }
    }

    /** @return whether a ball is already being fed or given time to clear the launcher */
    boolean isCommitted() {
        return phase == Phase.FEEDING || phase == Phase.HOLDING_HEIGHT;
    }

    /** @return current phase for telemetry */
    Phase getPhase() {
        return phase;
    }

    /**
     * Starts a new timed phase.
     *
     * @param nextPhase phase to enter
     */
    private void enterPhase(Phase nextPhase) {
        phase = nextPhase;
        phaseTimer.reset();
    }

    /** Stops automatic operation immediately and returns the launcher to its resting height. */
    void stop() {
        enterPhase(Phase.IDLE);
        feedPower = 0;
        feeder.setPower(feedPower);
        flywheel.spin(false);
        height.setPosition(ShooterHeight.Position.DISENGAGED);
    }
}
