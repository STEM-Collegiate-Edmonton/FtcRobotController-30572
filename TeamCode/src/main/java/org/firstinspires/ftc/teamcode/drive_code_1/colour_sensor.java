package org.firstinspires.ftc.teamcode.drive_code_1;

import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class colour_sensor {
    private RevColorSensorV3 colourSensor;
    private NormalizedRGBA colours;
    private String guesstimate;

    public NormalizedRGBA getRGB() {
        return colourSensor.getNormalizedColors();
    }

    public double get_distance() {
        return colourSensor.getDistance(DistanceUnit.MM);
    }

    public String guess_colour() {
        colours = colourSensor.getNormalizedColors();
        if (colours.red > colours.green * 1.25 && colours.red > colours.blue * 2) {
            return "red";
        } else if (colours.blue > colours.green * 1.5 && colours.blue > colours.red * 2) {
            return "blue";
        } else if (colours.green > colours.blue && colours.green * 2 > colours.red * 1.2) {
            return "yellow";
        } else {
            return "unknown";
        }
    }

    public colour_sensor(HardwareMap hardwareMap) {
        colourSensor = hardwareMap.get(RevColorSensorV3.class, "colourSensor");
    }
}
