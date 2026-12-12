package org.firstinspires.ftc.teamcode.FORSYTH;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/** Tests live tuning values using the regular single-driver controls. */
@TeleOp(name = "FORSYTH Tuning", group = "FORSYTH")
public class ForsythTuningTeleOp extends ForsythSingleDriverTeleOp {
    private static final LiveTuning.Setting[] SETTINGS = LiveTuning.Setting.values();
    private static final int SETTINGS_PER_PAGE = 6;

    private int selectedIndex;
    private int reviewPage;
    private boolean editing;
    private boolean reviewing;

    /** Updates and displays the tuning menu before running the normal driver controls. */
    @Override
    public void loop() {
        boolean canEdit = shooter.getPhase() == ShotController.Phase.IDLE
                && !isFireRequested() && !gamepad1.right_bumper;
        updateMenu(canEdit);
        showMenu(canEdit);
        super.loop();
    }

    /**
     * Processes one menu action per loop. Edits apply to this OpMode immediately.
     *
     * @param canEdit whether the shooter is idle and neither shoot nor eject is held
     */
    private void updateMenu(boolean canEdit) {
        if (gamepad1.bWasPressed()) {
            if (editing) {
                editing = false;
            } else {
                reviewing = !reviewing;
            }
            return;
        }

        if (reviewing) {
            if (gamepad1.dpadUpWasPressed()) {
                reviewPage = Math.max(0, reviewPage - 1);
            } else if (gamepad1.dpadDownWasPressed()) {
                reviewPage = Math.min(getPageCount() - 1, reviewPage + 1);
            }
        } else if (gamepad1.aWasPressed()) {
            editing = !editing;
        } else if (editing) {
            if (canEdit && gamepad1.dpadLeftWasPressed()) {
                tuning.adjust(SETTINGS[selectedIndex], false);
            } else if (canEdit && gamepad1.dpadRightWasPressed()) {
                tuning.adjust(SETTINGS[selectedIndex], true);
            }
        } else if (gamepad1.dpadUpWasPressed()) {
            selectedIndex = (selectedIndex + SETTINGS.length - 1) % SETTINGS.length;
        } else if (gamepad1.dpadDownWasPressed()) {
            selectedIndex = (selectedIndex + 1) % SETTINGS.length;
        }
    }

    /**
     * Shows either the current menu selection or a page of values to copy.
     *
     * @param canEdit whether shot timing currently permits edits
     */
    private void showMenu(boolean canEdit) {
        telemetry.addLine("=== LIVE TUNING ===");
        if (reviewing) {
            telemetry.addData("Copy values before stopping", "Page %d of %d",
                    reviewPage + 1, getPageCount());
            int first = reviewPage * SETTINGS_PER_PAGE;
            int end = Math.min(first + SETTINGS_PER_PAGE, SETTINGS.length);
            for (int index = first; index < end; index++) {
                LiveTuning.Setting setting = SETTINGS[index];
                telemetry.addData(setting.name(), formatValue(tuning.get(setting)));
            }
            telemetry.addLine("D-pad up/down page | B back");
        } else {
            LiveTuning.Setting setting = SETTINGS[selectedIndex];
            telemetry.addData("Selected", "%d/%d | %s", selectedIndex + 1, SETTINGS.length, setting);
            telemetry.addData("Live value", "%s | Step %s", formatValue(tuning.get(setting)),
                    formatValue(setting.step));
            if (editing) {
                telemetry.addLine(canEdit ? "D-pad left/right change | A/B exit edit"
                        : "Finish the shot and release RT/RB to edit | A/B exit edit");
            } else {
                telemetry.addLine("D-pad up/down select | A edit | B review all values");
            }
        }
    }

    /** @return number of pages in the review screen */
    private int getPageCount() {
        return (SETTINGS.length + SETTINGS_PER_PAGE - 1) / SETTINGS_PER_PAGE;
    }

    /**
     * Formats a value for copying into RobotTuning.java.
     *
     * @param value current value or menu step
     * @return a decimal with a period separator and no trailing zeroes
     */
    private String formatValue(double value) {
        return java.math.BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    /** Lists the standard single-driver bindings and the tuning menu entry controls. */
    @Override
    void showControls() {
        super.showControls();
        telemetry.addLine("Live edits last for this run. Use B to review values before Stop.");
    }
}
