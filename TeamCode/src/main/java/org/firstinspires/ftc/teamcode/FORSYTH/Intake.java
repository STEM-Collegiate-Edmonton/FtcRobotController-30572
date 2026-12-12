package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

/** Runs the intake motor and two continuous rotation servos together. */
final class Intake {
    private final DcMotor motor;
    private final CRServo left;
    private final CRServo right;

    /**
     * Connects to the configured intake devices and stops them.
     *
     * @param hardwareMap robot hardware configuration
     */
    Intake(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotor.class, "intake");
        left = hardwareMap.get(CRServo.class, "leftIntakeServo");
        right = hardwareMap.get(CRServo.class, "rightIntakeServo");
        motor.setDirection(DcMotor.Direction.REVERSE);
        left.setDirection(CRServo.Direction.FORWARD);
        right.setDirection(CRServo.Direction.REVERSE);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        setPower(0);
    }

    /**
     * Applies the team's existing power convention to all three devices.
     *
     * @param power signed motor power from -1 to 1, with 0 stopping the intake
     */
    void setPower(double power) {
        motor.setPower(power);
        left.setPower(-power);
        right.setPower(-power);
    }
}
