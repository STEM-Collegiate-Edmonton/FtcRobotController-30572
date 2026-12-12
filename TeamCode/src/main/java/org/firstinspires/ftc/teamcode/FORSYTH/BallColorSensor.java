package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;

/** Defaults to pollen and selects nectar when red or blue exceeds green. */
final class BallColorSensor {
    private final RevColorSensorV3 sensor;
    private NormalizedRGBA lastColor;

    /**
     * Connects to the color sensor above the feeder wheels.
     *
     * @param hardwareMap robot hardware configuration
     */
    BallColorSensor(HardwareMap hardwareMap) {
        sensor = hardwareMap.get(RevColorSensorV3.class, "colourSensor");
    }

    /**
     * Takes a fresh reading immediately before starting a shot sequence.
     *
     * @return nectar when either red or blue is greater than green, otherwise pollen
     */
    ShooterHeight.Position readBallHeight() {
        lastColor = sensor.getNormalizedColors();
        if (lastColor.red > lastColor.green || lastColor.blue > lastColor.green) {
            return ShooterHeight.Position.NECTAR;
        }
        return ShooterHeight.Position.POLLEN;
    }

    /** @return the latest shot sample, or null before the first reading */
    NormalizedRGBA getLastColor() {
        return lastColor;
    }
}
