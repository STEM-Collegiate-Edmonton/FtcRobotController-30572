package org.firstinspires.ftc.teamcode.tuning;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;

import org.firstinspires.ftc.teamcode.drive_code_1.colour_sensor;

@TeleOp(name = "colour sensor test", group = "mechanism")
public class colour_sensor_test extends OpMode {
    colour_sensor colour_sensor = null;
    NormalizedRGBA colours;

    public void init() {
        colour_sensor = new colour_sensor(hardwareMap);
        telemetry.addLine("Initialized");
        telemetry.update();
    }

    public void loop() {
        colours = colour_sensor.getRGB();
        telemetry.addData("R", colours.red);
        telemetry.addData("G", colours.green);
        telemetry.addData("B", colours.blue);
        telemetry.addData("Detected colour", colour_sensor.guess_colour());
        telemetry.addData("Distance", colour_sensor.get_distance());
        telemetry.update();
    }
}
