package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;

/** Tracks normalized RGB peaks and uses the green peak as the nectar threshold. */
final class BallColorSensor {
    private final RevColorSensorV3 sensor;
    private float peakRed;
    private float peakGreen;
    private float peakBlue;

    /**
     * Connects to the color sensor above the feeder wheels.
     *
     * @param hardwareMap robot hardware configuration
     */
    BallColorSensor(HardwareMap hardwareMap) {
        sensor = hardwareMap.get(RevColorSensorV3.class, "colourSensor");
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
     * @return nectar if current red or blue exceeds the green peak, otherwise pollen
     */
    ShooterHeight.Position classify(NormalizedRGBA color) {
        if (color.red > peakGreen || color.blue > peakGreen) {
            return ShooterHeight.Position.NECTAR;
        }
        return ShooterHeight.Position.POLLEN;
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
