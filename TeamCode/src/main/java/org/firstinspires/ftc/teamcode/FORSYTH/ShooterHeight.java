package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

/** Positions both standard servos at the selected launcher height. */
final class ShooterHeight {
    /** Available launcher positions and their corresponding servo commands. */
    enum Position {
        /** Pollen shot height. */
        POLLEN(RobotTuning.POLLEN_HEIGHT),
        /** Nectar shot height. */
        NECTAR(RobotTuning.NECTAR_HEIGHT),
        /** Resting height. */
        DISENGAGED(RobotTuning.DISENGAGED_HEIGHT);

        private final double servoPosition;

        /**
         * Associates this height with a servo command.
         *
         * @param servoPosition logical position from 0 to 1
         */
        Position(double servoPosition) {
            this.servoPosition = servoPosition;
        }
    }

    private final Servo left;
    private final Servo right;
    private Position position;

    /**
     * Connects to the configured height servos and sets their resting position.
     *
     * @param hardwareMap robot hardware configuration
     */
    ShooterHeight(HardwareMap hardwareMap) {
        left = hardwareMap.get(Servo.class, "leftLauncherServo");
        right = hardwareMap.get(Servo.class, "rightLauncherServo");
        left.setDirection(Servo.Direction.REVERSE);
        right.setDirection(Servo.Direction.FORWARD);
        setPosition(Position.DISENGAGED);
    }

    /**
     * Sends the same logical position to both configured servos.
     *
     * @param position requested launcher height
     */
    void setPosition(Position position) {
        if (this.position != position) {
            left.setPosition(position.servoPosition);
            right.setPosition(position.servoPosition);
            this.position = position;
        }
    }

    /** @return most recently commanded height */
    Position getPosition() {
        return position;
    }
}
