# FORSYTH TeleOps

Select **FORSYTH Two Driver TeleOp**, **FORSYTH Single Driver TeleOp**, or **FORSYTH Tuning** on the Driver Station. All three use iterative FTC `OpMode` loops. Drive and intake inputs remain active while the launcher waits for speed, moves the height servos, feeds, and holds the selected height.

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
| 2 | D-pad up or down | Run the feeder manually forward or reverse while no shot is active. Manual feeding overrides automatic staging. |
| 2 | Left or right trigger | Select pollen or nectar height while automatic shooting is idle. Releasing both restores automatic height selection. |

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

All three modes show their control reference at INIT and during play. Live status includes drive mode, yaw, stick inputs, intake and feeder power, shot phase and phase time, shoot input, flywheel profile, command and measured speed, readiness window, and current height. **Run RGB peaks** shows the highest readings since the OpMode started. **Last shot sample** shows the shot's RGB readings, classification, and the nectar cutoff used for that shot.

## Shot sequence

1. The controller samples the sensor throughout the run and remembers the highest normalized red, green, and blue readings. While idle, it switches to nectar if current red or blue exceeds both the minimum signal and **30% of the highest green seen so far**. Otherwise, it switches to pollen if green exceeds the minimum signal and is at least as strong as both other channels. An empty or inconclusive reading leaves the last confirmed profile selected. Before any positive reading, pollen is the default.
2. Whenever no ball is confirmed, the feeder automatically advances at **Auto Stage Power**, even with shoot released. When the sensor confirms a ball, the feeder stops. Hold shoot to prepare the selected height and flywheel speed. The shot feeds at **Feed Forward Power** once the settle time has elapsed and the flywheel is within the readiness window for that ball.
3. The feeder runs for one timed pulse. The selected height stays locked even after the ball leaves the sensor or flywheel speed dips.
4. The feeder stops and the flywheel remains commanded at its target while the height stays locked for the post-feed hold. After the hold, a continued B press starts a fresh cycle when the flywheel recovers.

During **Staging Ball**, the shooter keeps the remembered height. Holding shoot while staging starts flywheel spin-up. Releasing shoot before the shot feeds cancels preparation, and automatic staging continues if the sensor sees no ball. Once the shot feeds, height and speed stay locked through the hold. Eject reverses the feeder, and Stop turns it off.

## Tuning

Select **FORSYTH Tuning**, then press INIT and START. Drive, intake, shoot, and eject use the single-driver controls.

| Control | Menu action |
| --- | --- |
| D-pad up or down | Move the `>` cursor, increase or decrease a draft value, or turn pages in **Show All Current Settings**. |
| A | Open a submenu, open a setting for editing, or apply the draft value. Finish the current shot and release shoot and eject before applying. |
| B | Go back one screen. From the edit screen, discard the draft. |

**Shooter**, **Feeder**, and **Intake** show the current values for their settings. **Drive Train** has no live-adjustable values. The edit screen shows the step, original value, and draft value.

In **Shooter**, adjust **Nectar Green Peak Fraction** in steps of 0.05. A lower fraction catches weaker red and blue readings. A higher fraction helps when pollen or background readings are being classified as nectar.

**Ball Color Minimum Signal** starts at **0.01**. Raise it if empty readings change the remembered profile. Lower it if real balls give weak readings and the profile stays on the previous ball.

In **Feeder**, **Auto Stage Power** starts at **0.50**. It can be set from **0.00** (disabled) to **1.00** in steps of **0.05**. This setting controls staging separately from the shot feed power.

Test applied changes with the usual driver controls as you tune. Open **Show All Current Settings** from the main menu to copy the applied values by their Java constant names before pressing Stop. Then update the matching constants in `RobotTuning.java` and rebuild once. Live changes are scoped to the current run.

The intake jog starts with a **500 ms pause**, then runs forward for **500 ms at 25% power**. The cycle repeats while the intake controls are released. Manual input takes over immediately and releasing it starts a fresh pause.

The configured targets are **1350 ticks/s for pollen** and **1300 ticks/s for nectar**. The readiness window extends **25 ticks/s** on either side of the selected target. The two-driver D-pad shifts both targets by the same amount, keeping the difference between them. Its flywheel spin-up toggle uses the remembered profile.

During play, the flywheel idles at half the lower of the two active targets, rounded up to a whole tick per second. With the configured 1300 ticks/s nectar target, idle is **650 ticks/s**. Eject and Stop command zero speed.

| Setting | Initial value | What to check on the robot |
| --- | ---: | --- |
| `HEIGHT_SETTLE_MS` | 200 ms | Both height servos reach nectar height before the feeder starts. |
| `POLLEN_HEIGHT_SETTLE_MS` | 350 ms | Both height servos reach pollen height before the feeder starts. |
| `FEED_PULSE_MS` | 600 ms | The feeder advances one ball far enough for the flywheel to take it. Check with consecutive balls staged to avoid feeding two in one pulse. |
| `POST_FEED_HOLD_MS` | 500 ms | Nectar clears the launcher before the height or flywheel command changes. |
| `POLLEN_POST_FEED_HOLD_MS` | 600 ms | Pollen clears the launcher before the height or flywheel command changes or the next ball is classified. |

Watch **Shot phase**, **Shooter height**, **Height settle**, and **Post-feed hold** on the Driver Station. Check a pollen shot, a nectar shot, and consecutive shots of different colors while holding the shoot control. Release the shoot control during a pollen feed to check that the launcher stays at pollen height for the full hold. The single-driver eject bumper still cancels immediately.

## Code and hardware

| Class | Responsibility | Hardware map names |
| --- | --- | --- |
| `ForsythTeleOp` | Two-driver gamepad inputs and control reference | |
| `ForsythSingleDriverTeleOp` | Single-driver gamepad inputs and control reference | |
| `ForsythTuningTeleOp` | Single-driver controls with an editable tuning menu | |
| `ForsythDriverOpMode` | Shared hardware lifecycle and live telemetry | |
| `ShotController` | Color selection, settle, feed, and hold timing | |
| `MecanumDrive` | Mecanum wheel mixing and field-heading reset | `frontLeftDrive`, `frontRightDrive`, `backLeftDrive`, `backRightDrive`, `imu` |
| `Intake` | One DC motor and two continuous rotation servos | `intake`, `leftIntakeServo`, `rightIntakeServo` |
| `Flywheel` | Encoder velocity control and readiness window | `launcher` |
| `Feeder` | Two continuous rotation servos | `leftMidtakeServo`, `rightMidtakeServo` |
| `ShooterHeight` | Two positional servos and three height presets | `leftLauncherServo`, `rightLauncherServo` |
| `BallColorSensor` | REV Color Sensor V3 reading and classification | `colourSensor` |
| `RobotTuning` | Shared tuning values | |
| `LiveTuning` | Per-run settings that start from the source defaults | |

Both FORSYTH OpModes set motor and servo directions at INIT to match the team's existing `drive_code_1/two_driver_teleop` subsystems.

| Subsystem | Forward devices | Reversed devices |
| --- | --- | --- |
| Drivetrain | Front right, back left | Front left, back right |
| Intake | Left intake servo | Intake motor, right intake servo |
| Flywheel | | Launcher motor |
| Feeder | Right midtake servo | Left midtake servo |
| Shooter height | Right height servo | Left height servo |

The intake motor receives the signed intake command and both intake servos receive its negative, matching the existing intake code. The feeder servos receive the same signed command as each other. The height servos receive the same logical position as each other. The IMU uses the existing logo-forward, USB-up hub orientation in `MecanumDrive.java`.
