package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

/** Controls the launcher motor using its encoder velocity. */
final class Flywheel {
    private final DcMotorEx motor;
    private int target = RobotTuning.FLYWHEEL_TARGET;
    private int minimum = RobotTuning.FLYWHEEL_MIN;
    private int maximum = RobotTuning.FLYWHEEL_MAX;
    private int commandedVelocity;

    /**
     * Connects to the launcher and enables encoder velocity control.
     *
     * @param hardwareMap robot hardware configuration
     */
    Flywheel(HardwareMap hardwareMap) {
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
        commandedVelocity = enabled ? target : 0;
        motor.setVelocity(commandedVelocity);
    }

    /**
     * Shifts the target and its readiness window together, keeping the lower limit nonnegative.
     *
     * @param change signed adjustment in encoder ticks per second
     */
    void adjustTarget(int change) {
        int adjustment = Math.max(change, -minimum);
        target += adjustment;
        minimum += adjustment;
        maximum += adjustment;
    }

    /** @return configured target in encoder ticks per second */
    int getTarget() {
        return target;
    }

    /** @return current motor command in encoder ticks per second */
    int getCommandedVelocity() {
        return commandedVelocity;
    }

    /** @return minimum ready velocity in encoder ticks per second */
    int getMinimum() {
        return minimum;
    }

    /** @return maximum ready velocity in encoder ticks per second */
    int getMaximum() {
        return maximum;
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
        return velocity >= minimum && velocity <= maximum;
    }
}
