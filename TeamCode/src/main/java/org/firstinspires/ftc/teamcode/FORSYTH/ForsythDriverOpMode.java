package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

/** Common hardware lifecycle and Driver Station display for the FORSYTH TeleOps. */
abstract class ForsythDriverOpMode extends OpMode {
    MecanumDrive drivetrain;
    Flywheel flywheel;
    ShotController shooter;
    LiveTuning tuning;
    private Intake intake;
    private ShooterHeight height;
    private BallColorSensor colorSensor;
    private boolean started;
    private boolean continuousIdle;

    /** Connects to the robot and displays the controls when the driver presses INIT. */
    @Override
    public final void init() {
        started = false;
        continuousIdle = true;
        tuning = new LiveTuning(getTuningProfile());
        drivetrain = new MecanumDrive(hardwareMap);
        intake = new Intake(hardwareMap, tuning);
        flywheel = new Flywheel(hardwareMap, tuning);
        height = new ShooterHeight(hardwareMap, tuning);
        colorSensor = new BallColorSensor(hardwareMap, tuning);
        shooter = new ShotController(flywheel, new Feeder(hardwareMap), height, colorSensor, tuning);
        telemetry.addLine("MEET_2 ready");
        showControls();
        telemetry.update();
    }

    /** Allows servo commands during play and during the subsequent Stop callback. */
    @Override
    public final void start() {
        started = true;
    }

    /** Adds the controls for this OpMode to the Driver Station display. */
    abstract void showControls();

    /** @return the starting tuning configuration for this OpMode */
    LiveTuning.Profile getTuningProfile() {
        return LiveTuning.Profile.STANDARD;
    }

    /**
     * Applies the stick inputs and updates the intake.
     *
     * @param fieldRelative whether to drive relative to the reset yaw
     * @param manualIntake whether a driver is using the intake controls
     * @param intakePower signed command for manual intake
     * @param shooting whether the driver is requesting a shot and eject is released
     */
    final void driveAndIntake(boolean fieldRelative, boolean manualIntake, double intakePower,
                              boolean shooting) {
        drivetrain.drive(-gamepad1.left_stick_y, gamepad1.left_stick_x, -gamepad1.right_stick_x,
                fieldRelative);
        boolean experimental = tuning.profile == LiveTuning.Profile.EXPERIMENTAL;
        if (experimental && idleToggleWasPressed()) {
            continuousIdle = !continuousIdle;
        }
        if (experimental && !manualIntake) {
            intake.updateHighThroughput(shooting, continuousIdle);
        } else {
            intake.update(manualIntake, intakePower);
        }
        if (experimental) {
            telemetry.addData("Idle intake", continuousIdle ? "Continuous" : "Jog");
            telemetry.addData("Active intake control",
                    manualIntake ? "Manual" : shooting ? "Jostle" : "Idle");
        }
    }

    /** @return whether gamepad 1 requested the experimental idle intake toggle */
    boolean idleToggleWasPressed() {
        return gamepad1.bWasPressed();
    }

    /**
     * Displays the live drive and shooter state followed by the control reference.
     *
     * @param fieldRelative active drive mode
     * @param fireRequested whether the driver is pressing the shoot control
     * @param spinUp whether the flywheel spin-up toggle is enabled
     * @param velocity measured flywheel velocity in encoder ticks per second
     */
    final void showStatus(boolean fieldRelative, boolean fireRequested,
                          boolean spinUp, double velocity) {
        telemetry.addLine("=== ROBOT STATUS ===");
        telemetry.addData("Drive", "%s | yaw %+.0f deg",
                fieldRelative ? "Field relative" : "Robot relative",
                drivetrain.getHeading(AngleUnit.DEGREES));
        telemetry.addData("Drive input", "Fwd %+.2f | Strafe %+.2f | Turn %+.2f",
                -gamepad1.left_stick_y, gamepad1.left_stick_x, -gamepad1.right_stick_x);
        telemetry.addData("Intake / Feeder", "%+.2f / %+.2f power",
                intake.getPower(), shooter.getFeedPower());
        telemetry.addData("Shot phase", shooter.getPhase().name().replace('_', ' '));
        if (shooter.getPhase() == ShotController.Phase.SEATING_BALL) {
            telemetry.addData("Staged ball pulse", "%.0f / %.0f ms",
                    shooter.getPhaseMilliseconds(), tuning.get(LiveTuning.Setting.FEED_STAGE_PULSE_MS));
        } else if (shooter.getPhase() == ShotController.Phase.PREPARING_SHOT) {
            telemetry.addData("Height settle", "%.0f / %.0f ms minimum",
                    shooter.getPhaseMilliseconds(), shooter.getHeightSettleMilliseconds());
            telemetry.addData("Flywheel stable", "%.0f / %.0f ms",
                    shooter.getFlywheelReadyMilliseconds(), shooter.getFlywheelReadyHoldMilliseconds());
        } else if (shooter.getPhase() == ShotController.Phase.HOLDING_HEIGHT) {
            telemetry.addData("Post-feed hold", "%.0f / %.0f ms",
                    shooter.getPhaseMilliseconds(), shooter.getPostFeedHoldMilliseconds());
        } else if (shooter.getPhase() != ShotController.Phase.IDLE) {
            telemetry.addData("Phase time", "%.0f ms", shooter.getPhaseMilliseconds());
        }
        telemetry.addData("Shooter inputs", "Fire %s | Spin-up %s",
                fireRequested ? "held" : "released", spinUp ? "on" : "off");
        boolean spinning = flywheel.getCommandedVelocity() != 0;
        String flywheelStatus = "Off";
        if (flywheel.isIdling()) {
            flywheelStatus = "Idle";
        } else if (spinning) {
            flywheelStatus = flywheel.isReady(velocity) ? "Ready" : "Outside window";
        }
        telemetry.addData("Flywheel", "%s | %.0f measured / %d commanded ticks/s",
                flywheelStatus, velocity, flywheel.getCommandedVelocity());
        telemetry.addData("Flywheel settings", "%s | %d target | %d–%d ready ticks/s",
                flywheel.getActiveProfile(), flywheel.getTarget(), flywheel.getMinimum(),
                flywheel.getMaximum());
        telemetry.addData("Shooter height", "%s | %.2f", height.getPosition(),
                height.getCommandedPosition());
        telemetry.addData("Remembered ball type", shooter.getRememberedHeight());
        telemetry.addData("Last staging distance", "%.0f mm | cutoff %.0f mm",
                colorSensor.getLastDistanceMillimeters(),
                tuning.get(LiveTuning.Setting.FEED_STAGED_DISTANCE_MM));
        if (Double.isFinite(shooter.getClosestStagedDistance())) {
            telemetry.addData("Closest staged distance", "%.0f mm", shooter.getClosestStagedDistance());
        }
        telemetry.addData("Run RGB peaks", "R %.3f G %.3f B %.3f",
                colorSensor.getPeakRed(), colorSensor.getPeakGreen(), colorSensor.getPeakBlue());
        NormalizedRGBA color = shooter.getLastBallColor();
        // Display the shot sample without querying the sensor again.
        if (shooter.getLastBallHeight() == null) {
            telemetry.addData("Last shot sample", "Waiting for a staged ball");
        } else if (color == null) {
            telemetry.addData("Last shot sample", "No RGB reading | Used %s", shooter.getLastBallHeight());
        } else {
            telemetry.addData("Last shot sample", "%s %s | R %.3f G %.3f B %.3f | Nectar cutoff %.3f",
                    shooter.didLastShotUseRememberedHeight() ? "Remembered" : "Confirmed",
                    shooter.getLastBallHeight(), color.red, color.green, color.blue,
                    shooter.getLastShotNectarCutoff());
        }
        showControls();
        telemetry.update();
    }

    /** Stops powered mechanisms immediately when the Driver Station stops this OpMode. */
    @Override
    public final void stop() {
        if (started && shooter != null) {
            shooter.stop();
        } else if (flywheel != null) {
            flywheel.spin(false);
        }
        if (started && intake != null) {
            intake.setPower(0);
        }
        if (drivetrain != null) {
            drivetrain.stop();
        }
        started = false;
    }
}
