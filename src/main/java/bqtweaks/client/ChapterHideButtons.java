package bqtweaks.client;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

import betterquesting.api.questing.IQuestLine;
import betterquesting.api2.client.gui.controls.PanelButton;
import betterquesting.api2.client.gui.controls.PanelButtonStorage;
import betterquesting.api2.client.gui.misc.GuiRectangle;
import betterquesting.api2.client.gui.misc.IGuiRect;
import betterquesting.api2.client.gui.panels.content.PanelGeneric;
import betterquesting.api2.client.gui.panels.lists.CanvasScrolling;
import betterquesting.api2.client.gui.resources.colors.GuiColorStatic;
import betterquesting.api2.client.gui.resources.textures.ColorTexture;
import betterquesting.api2.client.gui.themes.presets.PresetIcon;
import betterquesting.api2.utils.QuestTranslation;

/**
 * The eye buttons that hide or show a chapter, one at the right end of every row of the chapter list while its Lock
 * Tray is unlocked. The chapter's own button gets narrower to make room, and the rows of hidden chapters are dimmed.
 * The eye is a small button in the quest book theme's frame, with BetterQuesting's visibility icons: an open eye for a
 * shown chapter, a crossed-out one for a hidden chapter.
 */
public final class ChapterHideButtons {

    /** The eye button's width, taken off the right end of each row. */
    public static final int WIDTH = 16;

    /** BetterQuesting's chapter list rows are 16 pixels high. */
    private static final int ROW_HEIGHT = 16;
    /** Over the row's icon, badge and button (0 and -1), under the drag panel (-2). */
    private static final int DEPTH = -1;
    private static final int ICON_PADDING = 2;
    /** Space BetterQuesting leaves left of a chapter name, kept on its right too when the name is cut short. */
    private static final int TEXT_PADDING = 4;
    private static final String ELLIPSIS = "...";
    private static final int COLOR_DIMMED = 0x90000000;

    private ChapterHideButtons() {}

    /**
     * Adds the eye buttons to the chapter list BetterQuesting just built.
     *
     * @param list    the chapter list
     * @param buttons the list's chapter buttons, one per row, top to bottom
     * @param hidden  the chapters the player hid
     * @param host    the quest book screen
     */
    public static void attach(CanvasScrolling list, List<PanelButtonStorage<Map.Entry<UUID, IQuestLine>>> buttons,
        Set<UUID> hidden, ChapterListHost host) {
        int listWidth = list.getTransform()
            .getWidth();

        for (int row = 0; row < buttons.size(); row++) {
            PanelButtonStorage<Map.Entry<UUID, IQuestLine>> chapterButton = buttons.get(row);
            UUID id = chapterButton.getStoredValue()
                .getKey();
            boolean isHidden = hidden.contains(id);
            int y = row * ROW_HEIGHT;

            makeRoom(chapterButton);
            if (isHidden) {
                list.addPanel(
                    new PanelGeneric(
                        new GuiRectangle(0, y, listWidth - WIDTH, ROW_HEIGHT, DEPTH),
                        new ColorTexture(new GuiColorStatic(COLOR_DIMMED))));
            }
            list.addPanel(eyeButton(new GuiRectangle(listWidth - WIDTH, y, WIDTH, ROW_HEIGHT, DEPTH), id, isHidden, host));
        }
    }

    /** Narrows the chapter's button by the eye's width, and cuts its name short if it would run under the eye. */
    private static void makeRoom(PanelButton chapterButton) {
        IGuiRect transform = chapterButton.getTransform();

        if (!(transform instanceof GuiRectangle)) {
            return;
        }

        GuiRectangle rectangle = (GuiRectangle) transform;
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        String name = chapterButton.getText();
        int room = rectangle.w - WIDTH - (2 * TEXT_PADDING);

        rectangle.w -= WIDTH;
        if ((name != null) && (font.getStringWidth(name) > room)) {
            chapterButton.setText(font.trimStringToWidth(name, room - font.getStringWidth(ELLIPSIS)) + ELLIPSIS);
        }
    }

    private static PanelButton eyeButton(GuiRectangle place, UUID id, boolean isHidden, ChapterListHost host) {
        PanelButton eye = new PanelButton(place, -1, "");
        String action = isHidden ? "show_chapter" : "hide_chapter";

        eye.setIcon(
            (isHidden ? PresetIcon.ICON_VISIBILITY_HIDDEN : PresetIcon.ICON_VISIBILITY_NORMAL).getTexture(),
            ICON_PADDING);
        eye.setTooltip(
            Arrays.asList(
                QuestTranslation.translate("bqtweaks.btn." + action),
                QuestTranslation.translate("bqtweaks.tooltip." + action)));
        eye.setClickAction(clicked -> {
            HiddenChapters.toggle(id);
            ClientTasks.refreshChaptersNextTick(host);
        });
        return eye;
    }
}
