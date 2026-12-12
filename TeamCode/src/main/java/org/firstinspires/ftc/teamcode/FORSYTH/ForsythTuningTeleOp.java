package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import java.util.Locale;

import static org.firstinspires.ftc.teamcode.FORSYTH.LiveTuning.Setting.*;

/** Tests live tuning values using the regular single-driver controls. */
@TeleOp(name = "FORSYTH Tuning", group = "FORSYTH")
public class ForsythTuningTeleOp extends ForsythSingleDriverTeleOp {
    /** Entries on the main menu and the settings shown under each subsystem. */
    private enum Menu {
        SHOOTER("Shooter", POLLEN_VELOCITY, POLLEN_HEIGHT, NECTAR_VELOCITY, NECTAR_HEIGHT,
                DISENGAGED_HEIGHT, FLYWHEEL_BELOW_TARGET, FLYWHEEL_ABOVE_TARGET,
                POLLEN_HEIGHT_SETTLE_MS, HEIGHT_SETTLE_MS, NECTAR_GREEN_PEAK_FRACTION,
                BALL_COLOR_MIN_SIGNAL),
        FEEDER("Feeder", FEED_AUTO_STAGE_POWER, FEED_FORWARD_POWER, FEED_REVERSE_POWER, FEED_PULSE_MS,
                POLLEN_POST_FEED_HOLD_MS, POST_FEED_HOLD_MS),
        INTAKE("Intake", INTAKE_IDLE_POWER, INTAKE_IDLE_PULSE_MS, INTAKE_IDLE_PAUSE_MS),
        DRIVE_TRAIN("Drive Train"),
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

    private static final Menu[] MENUS = Menu.values();
    private static final LiveTuning.Setting[] SETTINGS = LiveTuning.Setting.values();
    private static final int SETTINGS_PER_PAGE = 6;
    private static final int REVIEW_PAGES = (SETTINGS.length + SETTINGS_PER_PAGE - 1)
            / SETTINGS_PER_PAGE;

    private Screen screen = Screen.MAIN;
    private int mainIndex;
    private int settingIndex;
    private int reviewPage;
    private double originalValue;
    private double draftValue;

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
        if (gamepad1.bWasPressed()) {
            screen = screen == Screen.EDIT ? Screen.SUBMENU : Screen.MAIN;
            return;
        }

        boolean enter = gamepad1.aWasPressed();
        int move = 0;
        if (gamepad1.dpadUpWasPressed()) {
            move = -1;
        } else if (gamepad1.dpadDownWasPressed()) {
            move = 1;
        }

        Menu menu = MENUS[mainIndex];
        switch (screen) {
            case MAIN:
                if (enter) {
                    settingIndex = 0;
                    reviewPage = 0;
                    screen = menu == Menu.ALL_SETTINGS ? Screen.REVIEW : Screen.SUBMENU;
                } else {
                    mainIndex = Math.floorMod(mainIndex + move, MENUS.length);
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
                reviewPage = Math.max(0, Math.min(REVIEW_PAGES - 1, reviewPage + move));
                break;
        }
    }

    /**
     * Draws the selected menu screen above the robot status display.
     *
     * @param canApply whether pressing A can apply the current draft
     */
    private void showMenu(boolean canApply) {
        Menu menu = MENUS[mainIndex];
        switch (screen) {
            case MAIN:
                telemetry.addLine("== TUNING MENU ==");
                for (int index = 0; index < MENUS.length; index++) {
                    telemetry.addLine((index == mainIndex ? "> " : "  ") + MENUS[index].label);
                }
                telemetry.addLine("D-pad up/down to select | A to enter");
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
                        reviewPage + 1, REVIEW_PAGES);
                int first = reviewPage * SETTINGS_PER_PAGE;
                int end = Math.min(first + SETTINGS_PER_PAGE, SETTINGS.length);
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
