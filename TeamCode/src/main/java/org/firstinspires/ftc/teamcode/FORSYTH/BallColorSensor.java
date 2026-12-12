package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

/** Reads ball proximity and tracks normalized RGB peaks for color classification. */
final class BallColorSensor {
    private final RevColorSensorV3 sensor;
    private final LiveTuning tuning;
    private float peakRed;
    private float peakGreen;
    private float peakBlue;
    private double lastDistanceMillimeters = Double.NaN;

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
        if (color == null) {
            return null;
        }
        peakRed = Math.max(peakRed, color.red);
        peakGreen = Math.max(peakGreen, color.green);
        peakBlue = Math.max(peakBlue, color.blue);
        return color;
    }

    /**
     * Classifies a current sample using the green peak, including the sample just taken.
     *
     * @param color current reading returned by sample
     * @return a confirmed ball type, or null for an empty or inconclusive reading
     */
    ShooterHeight.Position classify(NormalizedRGBA color) {
        if (color == null) {
            return null;
        }
        double minimumSignal = tuning.get(LiveTuning.Setting.BALL_COLOR_MIN_SIGNAL);
        if (tuning.profile != LiveTuning.Profile.STANDARD
                && color.blue > minimumSignal
                && color.blue > color.red * tuning.get(LiveTuning.Setting.BLUE_RED_RATIO)
                && color.blue > peakGreen * tuning.get(LiveTuning.Setting.BLUE_GREEN_PEAK_FRACTION)) {
            return ShooterHeight.Position.NECTAR;
        }
        double redOrBlue = Math.max(color.red, color.blue);
        if (redOrBlue > minimumSignal && redOrBlue > getNectarCutoff()) {
            return ShooterHeight.Position.NECTAR;
        }
        if (color.green > minimumSignal && color.green >= redOrBlue) {
            return ShooterHeight.Position.POLLEN;
        }
        return null;
    }

    /**
     * Reads the approximate distance from the sensor.
     *
     * @return distance in millimeters as reported by the sensor
     */
    double readDistance() {
        lastDistanceMillimeters = sensor.getDistance(DistanceUnit.MM);
        return lastDistanceMillimeters;
    }

    /**
     * Checks whether a measured distance is close enough to indicate a staged ball.
     *
     * @param distance measured sensor gap, in mm
     * @return whether the gap is within the staging range
     */
    boolean isStagedDistance(double distance) {
        return distance > 0 && distance <= tuning.get(LiveTuning.Setting.FEED_STAGED_DISTANCE_MM);
    }

    /**
     * Checks whether the range reading permits using RGB to identify a ball.
     *
     * @param distance current sensor gap, in mm, or an unavailable reading
     * @return whether to consider color for this sample
     */
    boolean canUseColor(double distance) {
        return !Double.isFinite(distance) || distance <= 0 || isStagedDistance(distance)
                || distance <= tuning.get(LiveTuning.Setting.BALL_COLOR_MAX_DISTANCE_MM);
    }

    /**
     * Estimates ball type from the closest observed gap during staging.
     *
     * @param distance closest sensor gap, in mm
     * @return a size-based profile, or null if color should decide
     */
    ShooterHeight.Position classifySize(double distance) {
        if (!isStagedDistance(distance)) {
            return null;
        }
        double split = tuning.get(LiveTuning.Setting.BALL_SIZE_SPLIT_MM);
        double band = tuning.get(LiveTuning.Setting.BALL_SIZE_COLOR_BAND_MM);
        if (distance < split - band) {
            return ShooterHeight.Position.NECTAR;
        }
        if (distance > split + band) {
            return ShooterHeight.Position.POLLEN;
        }
        return null;
    }

    /** @return the most recent distance reading in mm, or NaN before the first check */
    double getLastDistanceMillimeters() {
        return lastDistanceMillimeters;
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
