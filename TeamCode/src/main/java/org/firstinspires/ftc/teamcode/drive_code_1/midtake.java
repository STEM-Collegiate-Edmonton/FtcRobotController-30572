package org.firstinspires.ftc.teamcode.drive_code_1;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class midtake {
    private CRServo leftMidtakeServo = null;
    private CRServo rightMidtakeServo = null;

    public void init() {
        leftMidtakeServo.setPower(0);
        rightMidtakeServo.setPower(0);
        leftMidtakeServo.setDirection(CRServo.Direction.REVERSE);
    }

    public void set_power(double power) {
        leftMidtakeServo.setPower(power);
        rightMidtakeServo.setPower(power);
    }

    public midtake(HardwareMap hardwareMap) {
        leftMidtakeServo = hardwareMap.get(CRServo.class, "leftMidtakeServo");
        rightMidtakeServo = hardwareMap.get(CRServo.class, "rightMidtakeServo");
    }
}
