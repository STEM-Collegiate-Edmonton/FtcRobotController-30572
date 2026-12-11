package org.firstinspires.ftc.teamcode.drive_code_1;

import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class colour_sensor {
    private RevColorSensorV3 colourSensor;

    public NormalizedRGBA getRGB() {
        return colourSensor.getNormalizedColors();
    }

    public double get_distance() {
        return colourSensor.getDistance(DistanceUnit.MM);
    }

    public colour_sensor(HardwareMap hardwareMap) {
        colourSensor = hardwareMap.get(RevColorSensorV3.class, "colourSensor");
    }
}
