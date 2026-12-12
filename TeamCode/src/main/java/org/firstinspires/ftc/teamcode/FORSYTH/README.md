# MEET_2 TeleOps

## Best Running modes

| Driver Station entry | Purpose |
| --- | --- |
| **MEET_2 Best Running** | Single-driver controls with more sensitive blue detection, faster feeding, and intake jostling |
| **MEET_2 Best Running Two Driver** | Two-driver controls with the same experimental profile |
| **MEET_2 Best Running Tuning** | Single-driver tuning for the combined experimental profile |

The original three FORSYTH modes use their existing settings. In the experimental menus, open **Blue Detection** to edit the blue-specific green-peak fraction and blue-to-red ratio. The added rule defaults to blue above 15% of the green peak, above the minimum signal, and more than 1.10 times red. The existing red rule also applies.

The experimental profile starts with a 75 ms speed-ready hold, 75 ms height-settle waits, 0.25 staging power, a 125 ms staging pulse, a 400 ms feed pulse, and a 225 ms post-feed hold for either ball. These starting values are separate overrides in `ExperimentalTuning.java`. Shared settings such as flywheel targets start from `RobotTuning.java`, and live edits apply only to the running OpMode.

The experimental profile starts with 75% continuous forward intake. Tap gamepad 1 **B** to switch between continuous intake and the regular idle jog. While holding shoot, the intake DC motor runs forward at **0.33** for **180 ms**, then backward at **0.66** for **60 ms**, and repeats. The two intake servos stop during the jostle, and manual intake controls take priority. The idle selection takes effect when shoot and manual intake are released. In **MEET_2 Best Running Tuning**, gamepad 1 **B** toggles idle at the main menu and goes back in submenus. Gamepad 2 **B** toggles idle from any screen. Adjust the power settings and reverse duration under **Experimental Intake**. Forward time stays three times the reverse duration.

Select **MEET_2 Two Driver TeleOp**, **MEET_2 Single Driver TeleOp**, or **MEET_2 Tuning** on the Driver Station. All three use iterative FTC `OpMode` loops. Drive and intake inputs remain active while the launcher waits for speed, moves the height servos, feeds, and holds the selected height.

The intake and feeder servos receive their first power commands after START. The shooter-height servos also receive their first position commands after START. Pressing Stop during INIT leaves those servos alone.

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
2. Whenever no ball is staged, the feeder automatically advances at **Auto Stage Power**, even with shoot released. When color or distance first detects a ball, the feeder continues at that power for one **Staged Ball Pulse (ms)**, then stops. It remembers the staged ball if the pulse moves it out of the sensor's view. If its color is unclear, the shooter uses the remembered profile unless color is confirmed before feeding. Hold shoot to prepare the height and flywheel. The feeder waits at zero power until the height has settled and the flywheel has stayed within its ready speed window for **Flywheel Ready Hold**, then runs at **Feed Forward Power** for the shot.
3. The feeder runs for one timed pulse. The selected height stays locked even after the ball leaves the sensor or flywheel speed dips.
4. The feeder stops and the flywheel remains commanded at its target while the height stays locked for the post-feed hold. After the hold, a continued B press starts a fresh cycle when the flywheel recovers.

During **Staging Ball**, the shooter keeps the remembered height. Holding shoot while staging starts flywheel spin-up. Releasing shoot before the shot feeds cancels preparation, and automatic staging continues if the sensor sees no ball. Once the shot feeds, height and speed stay locked through the hold. Eject reverses the feeder, and Stop turns it off.

## Tuning

Select **MEET_2 Tuning**, then press INIT and START. Drive, intake, shoot, and eject use the single-driver controls.

| Control | Menu action |
| --- | --- |
| D-pad up or down | Move the `>` cursor, increase or decrease a draft value, or turn pages in **Show All Current Settings**. |
| A | Open a submenu, open a setting for editing, or apply the draft value. Finish the current shot and release shoot and eject before applying. |
| B | Go back one screen. From the edit screen, discard the draft. |

**Shooter**, **Feeder**, and **Intake** show the current values in the same order as `RobotTuning.java` and **Show All Current Settings**. Two-driver control settings can be recorded from the tuning menu and tested after copying them into the source. **Drive Train** has no live-adjustable values. The edit screen shows the step, original value, and draft value.

In **Shooter**, adjust **Nectar Green Peak Fraction** in steps of 0.05. A lower fraction catches weaker red and blue readings. A higher fraction helps when pollen or background readings are being classified as nectar.

**Ball Color Minimum Signal** starts at **0.01**. Raise it if empty readings change the remembered profile. Lower it if real balls give weak readings and the profile stays on the previous ball.

In **Feeder**, **Auto Stage Power** starts at **0.10**. It can be set from **0.00** (disabled) to **1.00** in steps of **0.05**. This setting controls staging separately from the shot feed power.

**Staged Ball Distance (mm)** starts at **40 mm**. It controls how close an object must be before distance alone stages it. **Color Detection Range (mm)** starts at **55 mm** and lets a positive color reading stage a ball even beyond the distance-only cutoff. Use **Last staging distance** on the Driver Station to check the readings for a ball and an empty feeder.

FIRST lists pollen at about **71 mm** in diameter and nectar at about **91 mm**. With a 96 mm sensor mount and a centered ball resting on the base, the nominal gaps are about **25 mm** for pollen and **5 mm** for nectar. The sensor reads roughly **90 mm** with the feeder empty. [BIOBUZZ Competition Manual, section 9.8](https://ftc-resources.firstinspires.org/ftc/game/manual-09#page=12)

The controller uses the closest gap seen during the staging pulse. **Ball Size Split (mm)** starts at **15 mm**, with a **5 mm** band on either side where color decides. A gap under 10 mm can identify nectar even with unclear color. A gap over 20 mm can identify pollen, but a positive nectar color takes priority. The REV sensor estimates proximity from reflected light, so use **Closest staged distance** with both balls to tune the split for this robot. When distance is unavailable, classification uses color. [REV Color Sensor V3 application information](https://docs.revrobotics.com/rev-crossover-products/sensors/color-sensor/application-examples)

**Staged Ball Pulse (ms)** starts at **150 ms** and changes in **25 ms** steps. It runs at **Auto Stage Power**. Set its duration to **0** to stop the feeder immediately when a ball is first detected.

Test applied changes with the usual driver controls as you tune. Open **Show All Current Settings** from the main menu to copy the applied values by their Java constant names before pressing Stop. Then update the matching constants in `RobotTuning.java` and rebuild once. Live changes are scoped to the current run.

The intake jog starts with a **500 ms pause**, then runs forward for **300 ms at 50% power**. The cycle repeats while the intake controls are released. Manual input takes over immediately and releasing it starts a fresh pause.

The configured targets are **1350 ticks/s for pollen** and **1200 ticks/s for nectar**. The readiness window extends **15 ticks/s** on either side of the selected target. The two-driver D-pad shifts both targets by the same amount, keeping the difference between them. Its flywheel spin-up toggle uses the remembered profile.

During play, the flywheel idles at half the lower of the two active targets, rounded up to a whole tick per second. With the configured 1200 ticks/s nectar target, idle is **600 ticks/s**. Eject and Stop command zero speed.

| Setting | Initial value | What to check on the robot |
| --- | ---: | --- |
| `HEIGHT_SETTLE_MS` | 50 ms | Both height servos reach nectar height before the feeder starts. |
| `POLLEN_HEIGHT_SETTLE_MS` | 50 ms | Both height servos reach pollen height before the feeder starts. |
| `FLYWHEEL_READY_HOLD_MS` | 125 ms | Time continuously within the speed window before feeding. Leaving the window or changing the target restarts the wait. |
| `FEED_PULSE_MS` | 650 ms | The feeder advances one ball far enough for the flywheel to take it. Check with consecutive balls staged to avoid feeding two in one pulse. |
| `POST_FEED_HOLD_MS` | 675 ms | Nectar clears the launcher before the height or flywheel command changes. |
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
