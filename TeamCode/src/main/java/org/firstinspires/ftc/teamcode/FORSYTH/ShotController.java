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
        /** The feeder advances slowly while waiting for a staged ball. */
        STAGING_BALL,
        /** The feeder briefly advances the newly detected ball into its shooting position. */
        SEATING_BALL,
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
    private double readySinceMilliseconds = -1;
    private double feedPower;
    private boolean ballSeated;
    private boolean stagedColorConfirmed;
    private NormalizedRGBA stagedColor;
    private double closestStagedDistance = Double.POSITIVE_INFINITY;
    private ShooterHeight.Position stagedColorType;
    private ShooterHeight.Position lastConfirmedHeight;
    private ShooterHeight.Position lastBallHeight;
    private NormalizedRGBA lastBallColor;
    private boolean lastShotUsedRememberedHeight;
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
        if (phase == Phase.IDLE || phase == Phase.STAGING_BALL || phase == Phase.SEATING_BALL) {
            if (manualFeedActive && !fire) {
                ballSeated = false;
                if (phase != Phase.IDLE) {
                    enterPhase(Phase.IDLE);
                }
            } else {
                updateStaging(currentColor, fire);
            }
        } else if (phase == Phase.PREPARING_SHOT && lastShotUsedRememberedHeight) {
            ShooterHeight.Position detected = sensor.classify(currentColor);
            if (detected != null && sensor.canUseColor(sensor.readDistance())) {
                lastConfirmedHeight = detected;
                stagedColor = currentColor;
                stagedColorConfirmed = true;
                prepareShot(currentColor, false);
            }
        }

        int previousVelocityCommand = flywheel.getCommandedVelocity();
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
            case SEATING_BALL:
                height.setPosition(!fire && manualHeight != null ? manualHeight : getRememberedHeight());
                feedPower = tuning.get(FEED_AUTO_STAGE_POWER);
                break;
            case PREPARING_SHOT:
                double elapsedMilliseconds = phaseTimer.milliseconds();
                if (!ready) {
                    readySinceMilliseconds = -1;
                } else if (readySinceMilliseconds < 0
                        || previousVelocityCommand != flywheel.getCommandedVelocity()) {
                    readySinceMilliseconds = elapsedMilliseconds;
                }
                double readyMilliseconds = elapsedMilliseconds - readySinceMilliseconds;
                if (ready && readyMilliseconds >= getFlywheelReadyHoldMilliseconds()
                        && elapsedMilliseconds >= getHeightSettleMilliseconds()) {
                    ballSeated = false;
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
     * Runs a single seating pulse and remembers the ball even if it moves past the sensor.
     *
     * @param color latest RGB reading
     * @param fire whether the driver wants to shoot as soon as the ball is seated
     */
    private void updateStaging(NormalizedRGBA color, boolean fire) {
        boolean samplingDistance = !ballSeated || phase == Phase.SEATING_BALL;
        double distance = samplingDistance ? sensor.readDistance() : Double.NaN;
        boolean close = sensor.isStagedDistance(distance);
        ShooterHeight.Position detected = sensor.canUseColor(distance) ? sensor.classify(color) : null;
        if (!ballSeated && (close || detected != null)) {
            ballSeated = true;
            stagedColor = color;
            stagedColorConfirmed = false;
            stagedColorType = null;
            closestStagedDistance = Double.POSITIVE_INFINITY;
            if (tuning.get(FEED_STAGE_PULSE_MS) > 0) {
                enterPhase(Phase.SEATING_BALL);
            }
        }
        if (ballSeated) {
            if (close) {
                closestStagedDistance = Math.min(closestStagedDistance, distance);
            }
            if (detected != null && (stagedColorType == null
                    || (stagedColorType == ShooterHeight.Position.POLLEN
                    && detected == ShooterHeight.Position.NECTAR))) {
                stagedColor = color;
                stagedColorType = detected;
            }
            ShooterHeight.Position sizeType = sensor.classifySize(closestStagedDistance);
            ShooterHeight.Position stagedType = stagedColorType;
            if (stagedType == null || sizeType == ShooterHeight.Position.NECTAR) {
                stagedType = sizeType;
            }
            stagedColorConfirmed = stagedType != null;
            if (stagedColorConfirmed) {
                lastConfirmedHeight = stagedType;
            }
        }
        flywheel.selectBall(getRememberedHeight());
        if (phase == Phase.SEATING_BALL) {
            if (phaseTimer.milliseconds() < tuning.get(FEED_STAGE_PULSE_MS)) {
                return;
            }
            enterPhase(Phase.IDLE);
        }
        if (fire && ballSeated) {
            prepareShot(stagedColor, !stagedColorConfirmed);
        } else {
            Phase nextPhase = ballSeated ? Phase.IDLE : Phase.STAGING_BALL;
            if (phase != nextPhase) {
                enterPhase(nextPhase);
            }
        }
    }

    /**
     * Locks the staged profile and starts the height and speed waits.
     *
     * @param color RGB reading associated with the staged ball
     * @param usedRememberedHeight whether the color reading was inconclusive
     */
    private void prepareShot(NormalizedRGBA color, boolean usedRememberedHeight) {
        lastBallColor = color;
        lastShotNectarCutoff = sensor.getNectarCutoff();
        lastShotUsedRememberedHeight = usedRememberedHeight;
        lastBallHeight = getRememberedHeight();
        height.setPosition(lastBallHeight);
        flywheel.selectBall(lastBallHeight);
        enterPhase(Phase.PREPARING_SHOT);
    }

    /**
     * Immediately cancels the shot, disengages the height, and reverses the feeder.
     * Call every loop while the driver holds the eject control.
     *
     * @return measured flywheel velocity in ticks per second
     */
    double eject() {
        sensor.sample();
        ballSeated = false;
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

    /** @return whether proximity confirmed the last shot while its color was inconclusive */
    boolean didLastShotUseRememberedHeight() {
        return lastShotUsedRememberedHeight;
    }

    /** @return the nectar cutoff used to classify the last shot sample */
    double getLastShotNectarCutoff() {
        return lastShotNectarCutoff;
    }

    /** @return elapsed milliseconds in the current phase */
    double getPhaseMilliseconds() {
        return phaseTimer.milliseconds();
    }

    /** @return the closest gap measured for the most recently staged ball, in mm */
    double getClosestStagedDistance() {
        return closestStagedDistance;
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

    /** @return how long the flywheel has continuously measured within its ready window this shot */
    double getFlywheelReadyMilliseconds() {
        return readySinceMilliseconds < 0 ? 0 : phaseTimer.milliseconds() - readySinceMilliseconds;
    }

    /** @return required time in the ready speed window before feeding, in milliseconds */
    double getFlywheelReadyHoldMilliseconds() {
        return tuning.get(FLYWHEEL_READY_HOLD_MS);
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
        readySinceMilliseconds = -1;
        phaseTimer.reset();
    }

    /** Stops automatic operation immediately and returns the launcher to its resting height. */
    void stop() {
        enterPhase(Phase.IDLE);
        ballSeated = false;
        feedPower = 0;
        feeder.setPower(feedPower);
        flywheel.spin(false);
        height.setPosition(ShooterHeight.Position.DISENGAGED);
    }
}
