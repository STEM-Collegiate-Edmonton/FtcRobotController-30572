package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;

/** Tracks normalized RGB peaks and derives the nectar cutoff from the green peak. */
final class BallColorSensor {
    private final RevColorSensorV3 sensor;
    private final LiveTuning tuning;
    private float peakRed;
    private float peakGreen;
    private float peakBlue;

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
     * Reads the sensor once and updates the RGB peaks for this OpMode run.
     *
     * @return the current normalized color reading
     */
    NormalizedRGBA sample() {
        NormalizedRGBA color = sensor.getNormalizedColors();
        peakRed = Math.max(peakRed, color.red);
        peakGreen = Math.max(peakGreen, color.green);
        peakBlue = Math.max(peakBlue, color.blue);
        return color;
    }

    /**
     * Classifies a current sample using the green peak, including the sample just taken.
     *
     * @param color current reading returned by sample
     * @return nectar if current red or blue exceeds the configured cutoff, otherwise pollen
     */
    ShooterHeight.Position classify(NormalizedRGBA color) {
        double cutoff = getNectarCutoff();
        if (color.red > cutoff || color.blue > cutoff) {
            return ShooterHeight.Position.NECTAR;
        }
        return ShooterHeight.Position.POLLEN;
    }

    /** @return fraction of the current green peak that red or blue must exceed */
    double getNectarCutoff() {
        return peakGreen * tuning.get(LiveTuning.Setting.NECTAR_GREEN_PEAK_FRACTION);
    }

    /** @return highest red reading in this run */
    float getPeakRed() {
        return peakRed;
    }

    /** @return highest green reading in this run */
    float getPeakGreen() {
        return peakGreen;
    }

    /** @return highest blue reading in this run */
    float getPeakBlue() {
        return peakBlue;
    }
}
