package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;

import static org.firstinspires.ftc.teamcode.FORSYTH.LiveTuning.Setting.*;

/** Classifies the next ball using the team's normalized green-channel ratios. */
final class BallColorSensor {
    private final RevColorSensorV3 sensor;
    private final LiveTuning tuning;
    private NormalizedRGBA lastColor;

    /**
     * Connects to the color sensor above the feeder wheels.
     *
     * @param hardwareMap robot hardware configuration
     * @param tuning active tuning values for this OpMode
     */
    BallColorSensor(HardwareMap hardwareMap, LiveTuning tuning) {
        sensor = hardwareMap.get(RevColorSensorV3.class, "colourSensor");
        this.tuning = tuning;
    }

    /**
     * Takes a fresh reading immediately before starting a shot sequence.
     *
     * @return pollen for a yellow reading, or nectar for any other reading
     */
    ShooterHeight.Position readBallHeight() {
        lastColor = sensor.getNormalizedColors();
        if (lastColor.green > lastColor.blue * tuning.get(GREEN_TO_BLUE_RATIO)
                && lastColor.green > lastColor.red * tuning.get(GREEN_TO_RED_RATIO)) {
            return ShooterHeight.Position.POLLEN;
        }
        return ShooterHeight.Position.NECTAR;
    }

    /** @return the latest shot sample, or null before the first reading */
    NormalizedRGBA getLastColor() {
        return lastColor;
    }
}
