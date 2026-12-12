package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import java.util.Locale;

import static org.firstinspires.ftc.teamcode.FORSYTH.LiveTuning.Setting.*;

/** Tests live tuning values using the regular single-driver controls. */
@TeleOp(name = "MEET_2 Tuning", group = "MEET_2")
public class ForsythTuningTeleOp extends ForsythSingleDriverTeleOp {
    /** Entries on the main menu and the settings shown under each subsystem. */
    private enum Menu {
        SHOOTER("Shooter", POLLEN_VELOCITY, POLLEN_HEIGHT, NECTAR_VELOCITY, NECTAR_HEIGHT,
                DISENGAGED_HEIGHT, FLYWHEEL_BELOW_TARGET, FLYWHEEL_ABOVE_TARGET, FLYWHEEL_READY_HOLD_MS,
                FLYWHEEL_STEP, POLLEN_HEIGHT_SETTLE_MS, HEIGHT_SETTLE_MS, NECTAR_GREEN_PEAK_FRACTION,
                BALL_COLOR_MIN_SIGNAL, HEIGHT_TRIGGER_THRESHOLD, SINGLE_DRIVER_TRIGGER_THRESHOLD),
        FEEDER("Feeder", FEED_AUTO_STAGE_POWER, FEED_STAGED_DISTANCE_MM, BALL_COLOR_MAX_DISTANCE_MM, BALL_SIZE_SPLIT_MM,
                BALL_SIZE_COLOR_BAND_MM, FEED_STAGE_PULSE_MS,
                FEED_FORWARD_POWER, FEED_REVERSE_POWER, FEED_PULSE_MS, POLLEN_POST_FEED_HOLD_MS,
                POST_FEED_HOLD_MS),
        INTAKE("Intake", INTAKE_IDLE_POWER, INTAKE_IDLE_PULSE_MS, INTAKE_IDLE_PAUSE_MS,
                INTAKE_FORWARD_POWER, INTAKE_REVERSE_POWER, INTAKE_REVERSE_DIVISOR),
        DRIVE_TRAIN("Drive Train"),
        BLUE_DETECTION("Blue Detection", BLUE_GREEN_PEAK_FRACTION, BLUE_RED_RATIO),
        EXPERIMENTAL_INTAKE("Experimental Intake", HIGH_IDLE_POWER, AGITATION_FORWARD_POWER,
                AGITATION_REVERSE_POWER, AGITATION_REVERSE_MS),
        ALL_SETTINGS("Show All Current Settings");

        private final String label;
        private final LiveTuning.Setting[] settings;

        /**
         * Defines a main menu entry.
         *
         * @param label name displayed on the main menu
         * @param settings editable values listed in the submenu
         */
        Menu(String label, LiveTuning.Setting... settings) {
            this.label = label;
            this.settings = settings;
        }
    }

    /** Screens the driver can navigate with A and B. */
    private enum Screen {
        MAIN, SUBMENU, EDIT, REVIEW
    }

    private static final Menu[] STANDARD_MENUS = {Menu.SHOOTER, Menu.FEEDER, Menu.INTAKE,
            Menu.DRIVE_TRAIN, Menu.ALL_SETTINGS};
    private static final Menu[] EXPERIMENTAL_MENUS = {Menu.SHOOTER, Menu.FEEDER, Menu.INTAKE,
            Menu.DRIVE_TRAIN, Menu.BLUE_DETECTION, Menu.EXPERIMENTAL_INTAKE, Menu.ALL_SETTINGS};
    private static final LiveTuning.Setting[] SETTINGS = LiveTuning.Setting.values();
    private static final int SETTINGS_PER_PAGE = 6;

    /** @return the menu entries for the selected profile */
    private Menu[] getMenus() {
        return getTuningProfile() == LiveTuning.Profile.EXPERIMENTAL ? EXPERIMENTAL_MENUS : STANDARD_MENUS;
    }

    /** @return the number of settings shown in the review for this profile */
    private int getSettingCount() {
        return getTuningProfile() == LiveTuning.Profile.EXPERIMENTAL
                ? SETTINGS.length : BLUE_GREEN_PEAK_FRACTION.ordinal();
    }

    /** @return the number of pages in the review screen */
    private int getReviewPages() {
        return (getSettingCount() + SETTINGS_PER_PAGE - 1) / SETTINGS_PER_PAGE;
    }

    private Screen screen = Screen.MAIN;
    private int mainIndex;
    private int settingIndex;
    private int reviewPage;
    private double originalValue;
    private double draftValue;
    private boolean mainMenuIdleTogglePressed;

    /** Updates the menu, then runs the usual single-driver control loop. */
    @Override
    public void loop() {
        ShotController.Phase phase = shooter.getPhase();
        boolean canApply = (phase == ShotController.Phase.IDLE || phase == ShotController.Phase.STAGING_BALL)
                && !isFireRequested() && !gamepad1.right_bumper;
        updateMenu(canApply);
        showMenu(canApply);
        super.loop();
    }

    /**
     * Handles one menu action. A draft becomes active only after confirmation.
     *
     * @param canApply whether no shot or eject is active
     */
    private void updateMenu(boolean canApply) {
        mainMenuIdleTogglePressed = false;
        if (gamepad1.bWasPressed()) {
            if (screen == Screen.MAIN && getTuningProfile() == LiveTuning.Profile.EXPERIMENTAL) {
                mainMenuIdleTogglePressed = true;
            } else {
                screen = screen == Screen.EDIT ? Screen.SUBMENU : Screen.MAIN;
            }
            return;
        }

        boolean enter = gamepad1.aWasPressed();
        int move = 0;
        if (gamepad1.dpadUpWasPressed()) {
            move = -1;
        } else if (gamepad1.dpadDownWasPressed()) {
            move = 1;
        }

        Menu[] menus = getMenus();
        Menu menu = menus[mainIndex];
        switch (screen) {
            case MAIN:
                if (enter) {
                    settingIndex = 0;
                    reviewPage = 0;
                    screen = menu == Menu.ALL_SETTINGS ? Screen.REVIEW : Screen.SUBMENU;
                } else {
                    mainIndex = Math.floorMod(mainIndex + move, menus.length);
                }
                break;
            case SUBMENU:
                if (menu.settings.length == 0) {
                    break;
                }
                if (enter) {
                    originalValue = tuning.get(menu.settings[settingIndex]);
                    draftValue = originalValue;
                    screen = Screen.EDIT;
                } else {
                    settingIndex = Math.floorMod(settingIndex + move, menu.settings.length);
                }
                break;
            case EDIT:
                LiveTuning.Setting setting = menu.settings[settingIndex];
                if (enter && canApply) {
                    tuning.set(setting, draftValue);
                    screen = Screen.SUBMENU;
                } else if (move != 0) {
                    draftValue = setting.stepFrom(draftValue, -move);
                }
                break;
            case REVIEW:
                reviewPage = Math.max(0, Math.min(getReviewPages() - 1, reviewPage + move));
                break;
        }
    }

    /** @return whether either controller requested the idle toggle during experimental tuning */
    @Override
    boolean idleToggleWasPressed() {
        boolean gamepad2TogglePressed = gamepad2.bWasPressed();
        return mainMenuIdleTogglePressed || gamepad2TogglePressed;
    }

    /**
     * Draws the selected menu screen above the robot status display.
     *
     * @param canApply whether pressing A can apply the current draft
     */
    private void showMenu(boolean canApply) {
        Menu[] menus = getMenus();
        Menu menu = menus[mainIndex];
        switch (screen) {
            case MAIN:
                telemetry.addLine("== TUNING MENU ==");
                for (int index = 0; index < menus.length; index++) {
                    telemetry.addLine((index == mainIndex ? "> " : "  ") + menus[index].label);
                }
                telemetry.addLine("D-pad up/down to select | A to enter");
                if (getTuningProfile() == LiveTuning.Profile.EXPERIMENTAL) {
                    telemetry.addLine("B toggles idle intake");
                }
                break;
            case SUBMENU:
                telemetry.addLine("== " + menu.label.toUpperCase(Locale.ROOT) + " ==");
                if (menu.settings.length == 0) {
                    telemetry.addLine("No live settings for this subsystem | B to go back");
                    break;
                }
                for (int index = 0; index < menu.settings.length; index++) {
                    LiveTuning.Setting setting = menu.settings[index];
                    telemetry.addLine((index == settingIndex ? "> " : "  ")
                            + setting.label + ": " + formatValue(setting, tuning.get(setting)));
                }
                telemetry.addLine("D-pad up/down to select | A to edit | B to go back");
                break;
            case EDIT:
                LiveTuning.Setting setting = menu.settings[settingIndex];
                telemetry.addLine("== " + setting.label.toUpperCase(Locale.ROOT) + " ==");
                telemetry.addLine("Step: " + formatValue(setting, setting.step));
                telemetry.addLine("Original Value: " + formatValue(setting, originalValue));
                telemetry.addLine("New Value: " + formatValue(setting, draftValue));
                telemetry.addLine("D-pad up/down to change setting");
                telemetry.addLine("A button to set value");
                telemetry.addLine("B button to cancel changes");
                if (!canApply) {
                    telemetry.addLine("Finish the shot and release RT/RB before applying");
                }
                break;
            case REVIEW:
                telemetry.addLine("== SHOW ALL CURRENT SETTINGS ==");
                telemetry.addData("Copy values before stopping", "Page %d of %d",
                        reviewPage + 1, getReviewPages());
                int first = reviewPage * SETTINGS_PER_PAGE;
                int end = Math.min(first + SETTINGS_PER_PAGE, getSettingCount());
                for (int index = first; index < end; index++) {
                    LiveTuning.Setting entry = SETTINGS[index];
                    telemetry.addData(entry.name(), formatValue(entry, tuning.get(entry)));
                }
                telemetry.addLine("D-pad up/down to change page | B to go back");
                break;
        }
    }

    /**
     * Formats values with consistent decimal places for the Driver Station.
     *
     * @param setting determines the displayed precision
     * @param value value to display
     * @return the formatted value
     */
    private String formatValue(LiveTuning.Setting setting, double value) {
        return String.format(Locale.ROOT, setting.step < 1 ? "%.2f" : "%.0f", value);
    }

    /** Lists the standard single-driver bindings and the tuning menu entry controls. */
    @Override
    void showControls() {
        super.showControls();
        telemetry.addLine("Live edits last for this run. Use Show All Current Settings before Stop.");
    }
}
