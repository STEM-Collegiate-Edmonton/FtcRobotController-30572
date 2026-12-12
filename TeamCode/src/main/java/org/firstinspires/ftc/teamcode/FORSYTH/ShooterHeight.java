package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import static org.firstinspires.ftc.teamcode.FORSYTH.LiveTuning.Setting.*;

/** Positions both standard servos at the selected launcher height. */
final class ShooterHeight {
    /** Available launcher positions and their corresponding servo commands. */
    enum Position {
        /** Pollen shot height. */
        POLLEN(POLLEN_HEIGHT),
        /** Nectar shot height. */
        NECTAR(NECTAR_HEIGHT),
        /** Resting height. */
        DISENGAGED(DISENGAGED_HEIGHT);

        private final LiveTuning.Setting setting;

        /**
         * Associates this height with a servo command.
         *
         * @param setting setting for the logical servo position
         */
        Position(LiveTuning.Setting setting) {
            this.setting = setting;
        }
    }

    private final Servo left;
    private final Servo right;
    private final LiveTuning tuning;
    private Position position;
    private double commandedPosition;

    /**
     * Connects to the configured height servos and sets their resting position.
     *
     * @param hardwareMap robot hardware configuration
     * @param tuning active tuning values for this OpMode
     */
    ShooterHeight(HardwareMap hardwareMap, LiveTuning tuning) {
        this.tuning = tuning;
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
        double servoPosition = tuning.get(position.setting);
        if (this.position != position || commandedPosition != servoPosition) {
            left.setPosition(servoPosition);
            right.setPosition(servoPosition);
            this.position = position;
            commandedPosition = servoPosition;
        }
    }

    /** @return most recently commanded height */
    Position getPosition() {
        return position;
    }

    /** @return most recent logical position sent to both servos */
    double getCommandedPosition() {
        return commandedPosition;
    }
}
