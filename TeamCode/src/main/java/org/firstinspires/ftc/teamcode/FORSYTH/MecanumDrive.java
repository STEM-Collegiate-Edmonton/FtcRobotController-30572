package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

/** Drives four mecanum wheels in robot-relative or field-relative mode. */
final class MecanumDrive {
    private final DcMotor frontLeft;
    private final DcMotor frontRight;
    private final DcMotor backLeft;
    private final DcMotor backRight;
    private final IMU imu;

    /**
     * Connects to the drivetrain and initializes the IMU for the team's hub mounting.
     *
     * @param hardwareMap robot hardware configuration
     */
    MecanumDrive(HardwareMap hardwareMap) {
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeftDrive");
        frontRight = hardwareMap.get(DcMotor.class, "frontRightDrive");
        backLeft = hardwareMap.get(DcMotor.class, "backLeftDrive");
        backRight = hardwareMap.get(DcMotor.class, "backRightDrive");
        imu = hardwareMap.get(IMU.class, "imu");

        frontLeft.setDirection(DcMotor.Direction.REVERSE);
        frontRight.setDirection(DcMotor.Direction.FORWARD);
        backLeft.setDirection(DcMotor.Direction.FORWARD);
        backRight.setDirection(DcMotor.Direction.REVERSE);

        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        stop();

        imu.initialize(new IMU.Parameters(new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.RIGHT ,
                RevHubOrientationOnRobot.UsbFacingDirection.BACKWARD)));
        resetHeading();
    }

    /**
     * Applies the team's mecanum mix and scales all powers equally if any exceed full power.
     *
     * @param forward positive for forward movement
     * @param strafe positive for movement to the right
     * @param rotate signed turn input
     * @param fieldRelative whether forward and strafe are relative to the reset heading
     */
    void drive(double forward, double strafe, double rotate, boolean fieldRelative) {
        if (fieldRelative) {
            double heading = getHeading(AngleUnit.RADIANS);
            double robotStrafe = strafe * Math.cos(-heading) - forward * Math.sin(-heading);
            double robotForward = strafe * Math.sin(-heading) + forward * Math.cos(-heading);
            strafe = robotStrafe;
            forward = robotForward;
        }

        double frontLeftPower = forward + strafe + rotate;
        double frontRightPower = forward - strafe - rotate;
        double backLeftPower = forward - strafe + rotate;
        double backRightPower = forward + strafe - rotate;

        double largestFront = Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower));
        double largestBack = Math.max(Math.abs(backLeftPower), Math.abs(backRightPower));
        double scale = Math.max(1.0, Math.max(largestFront, largestBack));

        frontLeft.setPower(frontLeftPower / scale);
        frontRight.setPower(frontRightPower / scale);
        backLeft.setPower(backLeftPower / scale);
        backRight.setPower(backRightPower / scale);
    }

    /** Uses the robot's current heading as field forward. */
    void resetHeading() {
        imu.resetYaw();
    }

    /**
     * Reads the robot heading relative to the last yaw reset.
     *
     * @param unit desired angle unit
     * @return current yaw in that unit
     */
    double getHeading(AngleUnit unit) {
        return imu.getRobotYawPitchRollAngles().getYaw(unit);
    }

    /** Sets all four wheel powers to zero. */
    void stop() {
        drive(0, 0, 0, false);
    }
}
