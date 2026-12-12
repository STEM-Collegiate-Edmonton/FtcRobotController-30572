package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import com.qualcomm.robotcore.util.ElapsedTime;

import static org.firstinspires.ftc.teamcode.FORSYTH.LiveTuning.Setting.*;

/** Coordinates one ball at a time while the TeleOp loop continues running. */
final class ShotController {
    /** Phases shown in Driver Station telemetry. */
    enum Phase {
        /** Manual controls are available. */
        IDLE,
        /** The feeder advances slowly while waiting for a confirmed ball. */
        STAGING_BALL,
        /** Height and speed are selected while the servos settle and the flywheel reaches speed. */
        PREPARING_SHOT,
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
    private final LiveTuning tuning;
    private final ElapsedTime phaseTimer = new ElapsedTime();
    private Phase phase = Phase.IDLE;
    private double feedPower;
    private ShooterHeight.Position lastConfirmedHeight;
    private ShooterHeight.Position lastBallHeight;
    private NormalizedRGBA lastBallColor;
    private double lastShotNectarCutoff;

    /**
     * Connects the subsystems that work together during a shot.
     *
     * @param flywheel launcher motor
     * @param feeder midtake servos
     * @param height launcher height servos
     * @param sensor color sensor above the feeder
     * @param tuning active tuning values for this OpMode
     */
    ShotController(Flywheel flywheel, Feeder feeder, ShooterHeight height, BallColorSensor sensor,
                   LiveTuning tuning) {
        this.flywheel = flywheel;
        this.feeder = feeder;
        this.height = height;
        this.sensor = sensor;
        this.tuning = tuning;
    }

    /**
     * Advances the sequence and sends commands for this TeleOp loop.
     * Releasing fire cancels shot preparation. The feeder can still stage the next ball.
     *
     * @param fire whether the driver is requesting a shot
     * @param spinUp whether the driver wants the flywheel running between shots
     * @param manualFeedActive whether the driver is overriding automatic staging
     * @param manualFeed requested feeder power when no automatic shot is active
     * @param manualHeight requested idle height, or null to use the remembered ball type
     * @return measured flywheel velocity used for this update, in ticks per second
     */
    double update(boolean fire, boolean spinUp, boolean manualFeedActive, double manualFeed,
                  ShooterHeight.Position manualHeight) {
        NormalizedRGBA currentColor = sensor.sample();
        advanceTimedPhases();
        if (!fire && phase == Phase.PREPARING_SHOT) {
            enterPhase(Phase.IDLE);
        }
        if (phase == Phase.IDLE || phase == Phase.STAGING_BALL) {
            ShooterHeight.Position detected = sensor.classify(currentColor);
            if (detected != null) {
                lastConfirmedHeight = detected;
            }
            flywheel.selectBall(getRememberedHeight());
            if (fire && detected != null) {
                lastBallColor = currentColor;
                lastShotNectarCutoff = sensor.getNectarCutoff();
                lastBallHeight = detected;
                height.setPosition(lastBallHeight);
                enterPhase(Phase.PREPARING_SHOT);
            } else {
                Phase nextPhase = detected == null && (fire || !manualFeedActive)
                        ? Phase.STAGING_BALL : Phase.IDLE;
                if (phase != nextPhase) {
                    enterPhase(nextPhase);
                }
            }
        }

        if (spinUp || fire || isCommitted()) {
            flywheel.spin(true);
        } else {
            flywheel.idle();
        }
        double velocity = flywheel.getVelocity();
        boolean ready = flywheel.isReady(velocity);
        feedPower = 0;

        switch (phase) {
            case IDLE:
                height.setPosition(manualHeight == null ? getRememberedHeight() : manualHeight);
                feedPower = manualFeed;
                break;
            case STAGING_BALL:
                height.setPosition(!fire && manualHeight != null ? manualHeight : getRememberedHeight());
                feedPower = tuning.get(FEED_AUTO_STAGE_POWER);
                break;
            case PREPARING_SHOT:
                if (ready && phaseTimer.milliseconds() >= getHeightSettleMilliseconds()) {
                    enterPhase(Phase.FEEDING);
                    feedPower = tuning.get(FEED_FORWARD_POWER);
                }
                break;
            case FEEDING:
                feedPower = tuning.get(FEED_FORWARD_POWER);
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
        sensor.sample();
        if (phase != Phase.EJECTING) {
            enterPhase(Phase.EJECTING);
        }
        flywheel.spin(false);
        height.setPosition(ShooterHeight.Position.DISENGAGED);
        feedPower = tuning.get(FEED_REVERSE_POWER);
        feeder.setPower(feedPower);
        return flywheel.getVelocity();
    }

    /** @return the most recent feeder power command */
    double getFeedPower() {
        return feedPower;
    }

    /** @return the height selected at the most recent detection for a shot, or null before one */
    ShooterHeight.Position getLastBallHeight() {
        return lastBallHeight;
    }

    /** @return the most recent positive ball type, or pollen before a positive reading */
    ShooterHeight.Position getRememberedHeight() {
        return lastConfirmedHeight == null ? ShooterHeight.Position.POLLEN : lastConfirmedHeight;
    }

    /** @return normalized RGB from the most recent shot sample, or null before sampling */
    NormalizedRGBA getLastBallColor() {
        return lastBallColor;
    }

    /** @return the nectar cutoff used to classify the last shot sample */
    double getLastShotNectarCutoff() {
        return lastShotNectarCutoff;
    }

    /** @return elapsed milliseconds in the current phase */
    double getPhaseMilliseconds() {
        return phaseTimer.milliseconds();
    }

    /** @return minimum settling time for the latched ball color, in milliseconds */
    double getHeightSettleMilliseconds() {
        return tuning.get(lastBallHeight == ShooterHeight.Position.POLLEN
                ? POLLEN_HEIGHT_SETTLE_MS : HEIGHT_SETTLE_MS);
    }

    /** @return post-feed hold for the latched ball color, in milliseconds */
    double getPostFeedHoldMilliseconds() {
        return tuning.get(lastBallHeight == ShooterHeight.Position.POLLEN
                ? POLLEN_POST_FEED_HOLD_MS : POST_FEED_HOLD_MS);
    }

    /** Stops the feeder at the end of its pulse and times the hold from that transition. */
    private void advanceTimedPhases() {
        if (phase == Phase.EJECTING) {
            enterPhase(Phase.IDLE);
        } else if (phase == Phase.FEEDING && phaseTimer.milliseconds() >= tuning.get(FEED_PULSE_MS)) {
            enterPhase(Phase.HOLDING_HEIGHT);
        } else if (phase == Phase.HOLDING_HEIGHT
                && phaseTimer.milliseconds() >= getPostFeedHoldMilliseconds()) {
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
