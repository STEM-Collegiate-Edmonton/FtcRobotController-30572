package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import static org.firstinspires.ftc.teamcode.FORSYTH.LiveTuning.Setting.*;

/** Controls the launcher motor using its encoder velocity. */
final class Flywheel {
    private final DcMotorEx motor;
    private final LiveTuning tuning;
    private LiveTuning.Setting selectedVelocity = POLLEN_VELOCITY;
    private int driverAdjustment;
    private int commandedVelocity;
    private boolean idling;

    /**
     * Connects to the launcher and enables encoder velocity control.
     *
     * @param hardwareMap robot hardware configuration
     * @param tuning active tuning values for this OpMode
     */
    Flywheel(HardwareMap hardwareMap, LiveTuning tuning) {
        this.tuning = tuning;
        motor = hardwareMap.get(DcMotorEx.class, "launcher");
        motor.setDirection(DcMotorEx.Direction.REVERSE);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        spin(false);
    }

    /**
     * Commands the target velocity or stops the motor.
     *
     * @param enabled whether the flywheel should spin
     */
    void spin(boolean enabled) {
        idling = false;
        commandedVelocity = enabled ? getTarget() : 0;
        motor.setVelocity(commandedVelocity);
    }

    /** Commands half the lower ball target, rounded up to a whole encoder tick per second. */
    void idle() {
        int lowerTarget = Math.min(getTarget(POLLEN_VELOCITY), getTarget(NECTAR_VELOCITY));
        commandedVelocity = (int) Math.ceil(lowerTarget / 2.0);
        idling = true;
        motor.setVelocity(commandedVelocity);
    }

    /** @return whether the flywheel is commanded to its idle speed */
    boolean isIdling() {
        return idling;
    }

    /**
     * Shifts both ball targets and their readiness windows together.
     *
     * @param change signed adjustment in encoder ticks per second
     */
    void adjustTarget(int change) {
        int lowestTarget = (int) Math.min(tuning.get(POLLEN_VELOCITY), tuning.get(NECTAR_VELOCITY));
        int lowestAllowedTarget = Math.min(lowestTarget,
                Math.max(1, (int) tuning.get(FLYWHEEL_BELOW_TARGET)));
        driverAdjustment = Math.max(lowestAllowedTarget - lowestTarget, driverAdjustment + change);
    }

    /**
     * Chooses the speed profile from the ball color sampled for this shot.
     *
     * @param ballHeight height that corresponds to the classified ball
     */
    void selectBall(ShooterHeight.Position ballHeight) {
        selectedVelocity = ballHeight == ShooterHeight.Position.POLLEN
                ? POLLEN_VELOCITY : NECTAR_VELOCITY;
    }

    /** @return which color profile is currently selected */
    String getActiveProfile() {
        return selectedVelocity == POLLEN_VELOCITY ? "Pollen" : "Nectar";
    }

    /** @return configured target in encoder ticks per second */
    int getTarget() {
        return getTarget(selectedVelocity);
    }

    /**
     * Applies the two-driver adjustment to the specified profile.
     *
     * @param profile ball velocity setting
     * @return adjusted target in encoder ticks per second
     */
    private int getTarget(LiveTuning.Setting profile) {
        return (int) Math.min(Integer.MAX_VALUE, tuning.get(profile) + driverAdjustment);
    }

    /** @return current motor command in encoder ticks per second */
    int getCommandedVelocity() {
        return commandedVelocity;
    }

    /** @return minimum ready velocity in encoder ticks per second */
    int getMinimum() {
        return Math.max(0, getTarget() - (int) tuning.get(FLYWHEEL_BELOW_TARGET));
    }

    /** @return maximum ready velocity in encoder ticks per second */
    int getMaximum() {
        return (int) Math.min(Integer.MAX_VALUE, getTarget() + tuning.get(FLYWHEEL_ABOVE_TARGET));
    }

    /** @return measured speed in encoder ticks per second */
    double getVelocity() {
        return motor.getVelocity();
    }

    /**
     * Checks whether the measured speed is within the firing window.
     *
     * @param velocity measured speed in encoder ticks per second
     * @return whether the flywheel is ready to feed
     */
    boolean isReady(double velocity) {
        return velocity >= getMinimum() && velocity <= getMaximum();
    }
}
