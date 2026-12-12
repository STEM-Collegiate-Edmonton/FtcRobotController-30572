package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import static org.firstinspires.ftc.teamcode.FORSYTH.LiveTuning.Setting.*;

/** Runs the intake motor and two continuous rotation servos together. */
final class Intake {
    private final DcMotor motor;
    private final CRServo left;
    private final CRServo right;
    private final LiveTuning tuning;
    private final ElapsedTime idleTimer = new ElapsedTime();
    private final ElapsedTime agitationTimer = new ElapsedTime();
    private boolean agitating;
    private boolean startIdleCycle = true;
    private double power;

    /**
     * Connects to the intake devices and stops the DC motor. Servo power is first sent after START.
     *
     * @param hardwareMap robot hardware configuration
     * @param tuning active tuning values for this OpMode
     */
    Intake(HardwareMap hardwareMap, LiveTuning tuning) {
        this.tuning = tuning;
        motor = hardwareMap.get(DcMotor.class, "intake");
        left = hardwareMap.get(CRServo.class, "leftIntakeServo");
        right = hardwareMap.get(CRServo.class, "rightIntakeServo");
        motor.setDirection(DcMotor.Direction.REVERSE);
        left.setDirection(CRServo.Direction.FORWARD);
        right.setDirection(CRServo.Direction.REVERSE);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        motor.setPower(0);
    }

    /**
     * Applies manual power or advances the idle jog without blocking the OpMode loop.
     *
     * @param manualActive whether a driver is using the intake controls
     * @param manualPower signed command to apply while manual control is active
     */
    void update(boolean manualActive, double manualPower) {
        agitating = false;
        if (manualActive) {
            startIdleCycle = true;
            setPower(manualPower);
            return;
        }

        if (startIdleCycle) {
            idleTimer.reset();
            startIdleCycle = false;
        }
        double pulse = tuning.get(INTAKE_IDLE_PULSE_MS);
        double pause = tuning.get(INTAKE_IDLE_PAUSE_MS);
        double cycleLength = pulse + pause;
        boolean jogging = pulse > 0 && idleTimer.milliseconds() % cycleLength >= pause;
        setPower(jogging ? tuning.get(INTAKE_IDLE_POWER) : 0);
    }

    /**
     * Runs high-throughput automatic intake control. Agitation drives only the DC motor.
     *
     * @param shooting whether the driver is holding the shoot control
     * @param continuousIdle whether to use continuous idle between shots
     */
    void updateHighThroughput(boolean shooting, boolean continuousIdle) {
        if (!shooting && !continuousIdle) {
            update(false, 0);
            return;
        }
        startIdleCycle = true;
        if (!shooting) {
            agitating = false;
            setPower(tuning.get(HIGH_IDLE_POWER));
            return;
        }
        if (!agitating) {
            agitationTimer.reset();
            agitating = true;
        }
        double reverseMilliseconds = tuning.get(AGITATION_REVERSE_MS);
        double forwardMilliseconds = 3 * reverseMilliseconds;
        boolean forward = agitationTimer.milliseconds() % (forwardMilliseconds + reverseMilliseconds)
                < forwardMilliseconds;
        power = forward ? tuning.get(AGITATION_FORWARD_POWER) : -tuning.get(AGITATION_REVERSE_POWER);
        motor.setPower(power);
        left.setPower(0);
        right.setPower(0);
    }

    /** @return the most recent signed intake power command */
    double getPower() {
        return power;
    }

    /**
     * Applies the team's existing power convention to all three devices.
     *
     * @param power signed motor power from -1 to 1, with 0 stopping the intake
     */
    void setPower(double power) {
        this.power = power;
        motor.setPower(power);
        left.setPower(-power);
        right.setPower(-power);
    }
}
