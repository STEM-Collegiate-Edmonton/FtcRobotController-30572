package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.HardwareMap;

/** Runs the two midtake servos that move balls into the flywheel. */
final class Feeder {
    private final CRServo left;
    private final CRServo right;

    /**
     * Connects to the configured midtake servos and stops them.
     *
     * @param hardwareMap robot hardware configuration
     */
    Feeder(HardwareMap hardwareMap) {
        left = hardwareMap.get(CRServo.class, "leftMidtakeServo");
        right = hardwareMap.get(CRServo.class, "rightMidtakeServo");
        left.setDirection(CRServo.Direction.REVERSE);
        right.setDirection(CRServo.Direction.FORWARD);
        setPower(0);
    }

    /**
     * Commands both midtake servos.
     *
     * @param power signed power from -1 to 1, with positive power feeding forward
     */
    void setPower(double power) {
        left.setPower(power);
        right.setPower(power);
    }
}
