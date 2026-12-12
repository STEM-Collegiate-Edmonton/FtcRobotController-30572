# FORSYTH TeleOps

Select **FORSYTH Two Driver TeleOp** or **FORSYTH Single Driver TeleOp** on the Driver Station. Both use iterative FTC `OpMode` loops. Drive and intake inputs remain active while the launcher waits for speed, moves the height servos, feeds, and holds the selected height.

## Two-driver controls

| Gamepad | Control | Action |
| --- | --- | --- |
| 1 | Left stick, right stick X | Drive and strafe with the left stick. Turn with the right stick. |
| 1 | Right and left triggers | Run the intake forward and reverse. Releasing both starts the idle jog cycle. |
| 1 | Right bumper + X | Toggle between field-relative and robot-relative drive once per press. Starts field-relative. |
| 1 | Hold left bumper and tap X | Reset field-forward heading. |
| 2 | Hold B | Run the automatic shot sequence repeatedly. Release during preparation to cancel or during feeding to finish the current shot and stop cycling. |
| 2 | Tap Y | Toggle flywheel spin-up between shots. |
| 2 | D-pad left or right | Decrease or increase the flywheel target and readiness window by 50 ticks/s. Input during feeding or the hold has no effect. |
| 2 | D-pad up or down | Run the feeder manually forward or reverse while automatic shooting is idle. Manual feeding directly runs the servos. |
| 2 | Left or right trigger | Select pollen or nectar height while automatic shooting is idle. Release both to disengage. |

## Single-driver controls

All controls are on gamepad 1. Drive is always field-relative.

| Control | Action |
| --- | --- |
| Left stick | Drive forward/back and strafe left/right. |
| Right stick X | Rotate. |
| Tap Y | Set the current heading as field forward. |
| Left trigger | Run intake at full forward power. Releasing both intake controls starts the idle jog cycle. |
| Hold left bumper | Reverse the intake to spit out a ball. Takes priority over the left trigger. |
| Hold right trigger | Spin up and run automatic shots. Release during preparation to cancel or during feeding to finish the current shot. |
| Hold right bumper | Cancel the shot immediately, disengage the height servos, turn off the flywheel command, and reverse the feeder while held. Release to stop reversing. If the right trigger is still held, a fresh shot sequence begins. |

## Driver Station telemetry

Both modes show their control reference at INIT and during play. Live status includes drive mode, yaw, stick inputs, intake and feeder power, shot phase and phase time, shoot input, flywheel command and measured speed, readiness window, current height, and the RGB channels and classification from the last shot sample. The sample changes only when the next shot reads the sensor.

## Shot sequence

1. With a ball staged under the sensor, hold B. The flywheel accelerates into its readiness window.
2. The sensor takes one normalized color reading. Yellow selects pollen and every other reading selects nectar. The height servos move to that position. Feed begins once the settle time has elapsed and flywheel speed is in range.
3. The feeder runs for one timed pulse. The selected height stays locked even after the ball leaves the sensor or flywheel speed dips.
4. The feeder stops and the flywheel remains commanded at its target while the height stays locked for the post-feed hold. After the hold, a continued B press starts a fresh cycle when the flywheel recovers.

The sensor classifies color. A missing or unclassified ball therefore selects nectar, and holding the shoot control can cycle the feeder with an empty path. The OpMode Stop button stops the feeder, flywheel, intake, and drive without waiting for the shot sequence, and commands the height servos to disengage.

## Tuning

The intake starts with an **850 ms pause** at idle, then runs forward for **150 ms at 25% power**. The cycle repeats while the intake controls are released. Manual input takes over immediately and releasing it starts a fresh pause. Set the pulse power and timing with `INTAKE_IDLE_POWER`, `INTAKE_IDLE_PULSE_MS`, and `INTAKE_IDLE_PAUSE_MS` in `RobotTuning.java`.

All adjustable values are in `RobotTuning.java`. The existing flywheel target is 1350 ticks/s with a 1300–1400 ticks/s window. The existing servo positions are 0.30 for pollen, 0.39 for nectar, and 0.50 disengaged. The yellow test uses the same green-to-blue and green-to-red ratios.

| Setting | Initial value | What to check on the robot |
| --- | ---: | --- |
| `HEIGHT_SETTLE_MS` | 200 ms | Both height servos reach the selected position before the feeder starts. |
| `FEED_PULSE_MS` | 200 ms | The feeder advances one ball far enough for the flywheel to take it. Check with consecutive balls staged to avoid feeding two in one pulse. |
| `POST_FEED_HOLD_MS` | 300 ms | The ball clears the launcher before the height or flywheel command changes. |

These three timings are initial estimates. Watch **Shot phase**, **Height**, and **Flywheel speed (ticks/s)** on the Driver Station. Check a pollen shot, a nectar shot, and consecutive shots of different colors while holding B. Release B during a feed to check that the current shot completes.

## Code and hardware

| Class | Responsibility | Hardware map names |
| --- | --- | --- |
| `ForsythTeleOp` | Two-driver gamepad inputs and control reference | |
| `ForsythSingleDriverTeleOp` | Single-driver gamepad inputs and control reference | |
| `ForsythDriverOpMode` | Shared hardware lifecycle and live telemetry | |
| `ShotController` | Color selection, settle, feed, and hold timing | |
| `MecanumDrive` | Mecanum wheel mixing and field-heading reset | `frontLeftDrive`, `frontRightDrive`, `backLeftDrive`, `backRightDrive`, `imu` |
| `Intake` | One DC motor and two continuous rotation servos | `intake`, `leftIntakeServo`, `rightIntakeServo` |
| `Flywheel` | Encoder velocity control and readiness window | `launcher` |
| `Feeder` | Two continuous rotation servos | `leftMidtakeServo`, `rightMidtakeServo` |
| `ShooterHeight` | Two positional servos and three height presets | `leftLauncherServo`, `rightLauncherServo` |
| `BallColorSensor` | REV Color Sensor V3 reading and classification | `colourSensor` |
| `RobotTuning` | Shared tuning values | |

Both FORSYTH OpModes set motor and servo directions at INIT to match the team's existing `drive_code_1/two_driver_teleop` subsystems.

| Subsystem | Forward devices | Reversed devices |
| --- | --- | --- |
| Drivetrain | Front right, back left | Front left, back right |
| Intake | Left intake servo | Intake motor, right intake servo |
| Flywheel | | Launcher motor |
| Feeder | Right midtake servo | Left midtake servo |
| Shooter height | Right height servo | Left height servo |

The intake motor receives the signed intake command and both intake servos receive its negative, matching the existing intake code. The feeder servos receive the same signed command as each other. The height servos receive the same logical position as each other. The IMU uses the existing logo-forward, USB-up hub orientation in `MecanumDrive.java`.
