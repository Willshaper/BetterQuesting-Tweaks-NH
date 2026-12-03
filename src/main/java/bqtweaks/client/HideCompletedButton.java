package bqtweaks.client;

import java.util.Arrays;

import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;

import betterquesting.api2.client.gui.controls.PanelButton;
import betterquesting.api2.client.gui.misc.GuiAlign;
import betterquesting.api2.client.gui.misc.GuiTransform;
import betterquesting.api2.client.gui.resources.colors.GuiColorStatic;
import betterquesting.api2.client.gui.themes.presets.PresetIcon;
import betterquesting.api2.utils.QuestTranslation;
import bqtweaks.config.QuestBookConfig;

/**
 * The quest book's Hide Completed Quest Lines button, made the way BetterQuesting makes its own toggles in that column:
 * the frame and the check mark icon come from the quest book theme, and the icon is greyed out while completed
 * chapters are hidden, like the Hide Locked Quest Lines button above it.
 */
public final class HideCompletedButton {

    /** BetterQuesting's own toggles: the icon at full brightness while the thing is shown, dark grey while hidden. */
    private static final int SHOWN = 0xFFFFFFFF;
    private static final int HIDDEN = 0xFF444444;

    private HideCompletedButton() {}

    /**
     * @param y       the button's offset from the top of the quest book, in BetterQuesting's left button column
     * @param refresh rebuilds the quest book's chapter list
     */
    public static PanelButton create(int y, Runnable refresh) {
        final PanelButton button = new PanelButton(new GuiTransform(GuiAlign.TOP_LEFT, 8, y, 32, 16, -2), -1, "");
        final Runnable update = () -> {
            final boolean hidden = QuestBookConfig.hideCompletedQuestLines;
            button.setIcon(PresetIcon.ICON_TICK.getTexture(), new GuiColorStatic(hidden ? HIDDEN : SHOWN), 0);
            button.setTooltip(
                Arrays.asList(
                    QuestTranslation.translate("bqtweaks.btn.hide_completed_quest_lines"),
                    QuestTranslation.translate("betterquesting.tooltip.cycle." + hidden)));
        };

        update.run();
        button.setClickAction(clicked -> {
            QuestBookConfig.hideCompletedQuestLines = !QuestBookConfig.hideCompletedQuestLines;
            ConfigurationManager.save(QuestBookConfig.class);
            update.run();
            refresh.run();
        });
        return button;
    }
}
