package bqtweaks.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;

import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import bqtweaks.order.Orders;

import betterquesting.api.questing.IQuestLine;
import betterquesting.api2.client.gui.controls.PanelButtonStorage;
import betterquesting.api2.client.gui.misc.GuiRectangle;
import betterquesting.api2.client.gui.misc.IGuiRect;
import betterquesting.api2.client.gui.panels.IGuiPanel;
import betterquesting.api2.client.gui.panels.lists.CanvasScrolling;
import betterquesting.api2.utils.QuestTranslation;

/**
 * Lies over the quest book's chapter list and lets the player drag a chapter to another place in it.
 *
 * <p>
 * Dragging only works while the list's Lock Tray button is unlocked, so a locked tray keeps the order safe from stray
 * drags. A press on a chapter goes to the chapter's button as usual, so a plain click still opens it. Only once the
 * mouse moves a few pixels with the button held does it become a drag. Letting go drops the chapter, and the release
 * is kept from the button. Letting go outside the list cancels the drag. The eye buttons at the right end of the rows
 * never start a drag.
 * </p>
 *
 * <p>
 * The list shows hidden chapters only while the tray is unlocked, but BetterQuesting's padlock doesn't rebuild the
 * list. So this panel, which is drawn every frame the list is open, rebuilds it when the padlock has changed.
 * </p>
 *
 * <p>
 * Minecraft 1.7.10 hands mouse events to a screen on the game tick, but draws every frame. So the frame that first
 * sees the button up drops the chapter, and the release event that follows a little later is swallowed. When the
 * game tick comes first, the release event does the drop instead.
 * </p>
 */
public class ChapterDragPanel implements IGuiPanel {

    /** BetterQuesting's chapter list rows are 16 pixels high, with the 16 pixel icon left of the button. */
    private static final int ROW_HEIGHT = 16;
    private static final int ICON_WIDTH = 16;
    /** Under the list's icons (0) and their badges (-1), so this panel gets the mouse first and draws last. */
    private static final int DEPTH = -2;
    private static final int DRAG_THRESHOLD = 3;
    /** Holding a dragged chapter this close to the list's top or bottom edge scrolls the list. */
    private static final int SCROLL_EDGE = 12;
    private static final float SCROLL_PIXELS_PER_MS = 0.25F;
    /** Space between the lifted row's edges and its chapter name. */
    private static final int TEXT_PADDING = 4;

    private static final int COLOR_SOURCE_ROW = 0x60000000;
    private static final int COLOR_DROP_LINE = 0xFFFFD040;
    private static final int COLOR_LIFTED_ROW = 0xD0101010;
    private static final int COLOR_LIFTED_TEXT = 0xFFFFFF;

    private final GuiRectangle transform;
    private final CanvasScrolling list;
    private final List<UUID> rows;
    private final List<String> names;
    private final ChapterListHost host;
    /** The Lock Tray was unlocked when the list was built. */
    private final boolean builtUnlocked;
    private boolean enabled = true;
    private boolean refreshQueued;

    private int pressedRow = -1;
    private int pressX;
    private int pressY;
    private boolean dragging;
    /** The drag was already dropped on a frame; the release event still to come must not reach the button. */
    private boolean swallowRelease;
    private int mouseX;
    private int mouseY;
    private long lastFrame;
    private float scrollCarry;

    private ChapterDragPanel(CanvasScrolling list, List<UUID> rows, List<String> names, ChapterListHost host,
        boolean builtUnlocked) {
        this.list = list;
        this.rows = rows;
        this.names = names;
        this.host = host;
        this.builtUnlocked = builtUnlocked;
        this.transform = new GuiRectangle(
            0,
            0,
            list.getTransform()
                .getWidth(),
            rows.size() * ROW_HEIGHT,
            DEPTH);
    }

    /**
     * Adds a drag panel for the chapter list BetterQuesting just built.
     *
     * @param list          the chapter list
     * @param buttons       the list's chapter buttons, one per row, top to bottom
     * @param host          the quest book screen
     * @param builtUnlocked the Lock Tray was unlocked when the list was built
     */
    public static void attach(CanvasScrolling list,
        List<PanelButtonStorage<Map.Entry<UUID, IQuestLine>>> buttons, ChapterListHost host, boolean builtUnlocked) {
        List<UUID> rows = new ArrayList<>(buttons.size());
        List<String> names = new ArrayList<>(buttons.size());

        for (PanelButtonStorage<Map.Entry<UUID, IQuestLine>> button : buttons) {
            Map.Entry<UUID, IQuestLine> entry = button.getStoredValue();

            rows.add(entry.getKey());
            names.add(QuestTranslation.translateQuestLineName(entry));
        }
        // Not culled: the panel spans every row, and must see the mouse wherever the list is scrolled to.
        list.addCulledPanel(new ChapterDragPanel(list, rows, names, host, builtUnlocked), false);
    }

    @Override
    public IGuiRect getTransform() {
        return transform;
    }

    @Override
    public void initPanel() {}

    @Override
    public void setEnabled(boolean state) {
        enabled = state;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public boolean onMouseClick(int mx, int my, int button) {
        if (button == 0) {
            swallowRelease = false;
        }
        if ((button == 0) && (rows.size() > 1)
            && (mx >= ICON_WIDTH)
            && (mx < transform.getWidth() - ChapterHideButtons.WIDTH)
            && transform.contains(mx, my)
            && host.bqtweaks$canReorder()) {
            pressedRow = Math.min(rows.size() - 1, my / ROW_HEIGHT);
            pressX = mx;
            pressY = my;
            mouseX = mx;
            mouseY = my;
            dragging = false;
        }
        // Never used up here: the chapter button under the mouse still gets the press.
        return false;
    }

    @Override
    public boolean onMouseRelease(int mx, int my, int button) {
        if (button != 0) {
            return false;
        }
        if (swallowRelease) {
            swallowRelease = false;
            return true;
        }
        if (pressedRow < 0) {
            return false;
        }

        int from = pressedRow;
        boolean wasDragging = dragging;

        cancel();
        if (!wasDragging) {
            return false;
        }
        drop(from, my);
        // Used up even when nothing moved, so the chapter button doesn't open its chapter.
        return true;
    }

    @Override
    public boolean onMouseScroll(int mx, int my, int scroll) {
        return false;
    }

    @Override
    public boolean onKeyTyped(char c, int keycode) {
        return false;
    }

    @Override
    public List<String> getTooltip(int mx, int my) {
        return null;
    }

    @Override
    public void drawPanel(int mx, int my, float partialTick) {
        if (!refreshQueued && (host.bqtweaks$canReorder() != builtUnlocked)) {
            refreshQueued = true;
            ClientTasks.refreshChaptersNextTick(host);
        }
        if (pressedRow < 0) {
            return;
        }

        // The list passes Integer.MIN_VALUE while the mouse is outside it; keep the last place it was seen.
        boolean inside = mx != Integer.MIN_VALUE;

        if (inside) {
            mouseX = mx;
            mouseY = my;
        }
        if (!Mouse.isButtonDown(0)) {
            if (dragging && inside) {
                drop(pressedRow, mouseY);
                swallowRelease = true;
            }
            // Outside the list it's a cancel; the list doesn't pass that release on anyway.
            cancel();
            return;
        }
        if (!dragging) {
            if ((Math.abs(mouseX - pressX) <= DRAG_THRESHOLD) && (Math.abs(mouseY - pressY) <= DRAG_THRESHOLD)) {
                return;
            }
            dragging = true;
            lastFrame = Minecraft.getSystemTime();
            scrollCarry = 0F;
        }

        scrollNearEdges();
        drawDrag();
    }

    private void scrollNearEdges() {
        long now = Minecraft.getSystemTime();
        long elapsed = Math.min(100L, now - lastFrame);
        int top = list.getScrollY();
        int height = list.getTransform()
            .getHeight();
        int direction = 0;

        lastFrame = now;
        if (mouseY < top + SCROLL_EDGE) {
            direction = -1;
        } else if (mouseY > top + height - SCROLL_EDGE) {
            direction = 1;
        }
        if (direction == 0) {
            scrollCarry = 0F;
            return;
        }

        scrollCarry += direction * elapsed * SCROLL_PIXELS_PER_MS;

        int step = (int) scrollCarry;
        int minimum = list.getScrollBounds()
            .getY();
        int maximum = minimum + list.getScrollBounds()
            .getHeight();

        if (step == 0) {
            return;
        }
        scrollCarry -= step;
        list.setScrollY(Math.max(minimum, Math.min(maximum, top + step)));
        // The mouse stays put on screen, so it is now over a different part of the list.
        mouseY += list.getScrollY() - top;
    }

    private void drawDrag() {
        Minecraft mc = Minecraft.getMinecraft();
        FontRenderer font = mc.fontRenderer;
        int width = transform.getWidth();
        int sourceY = pressedRow * ROW_HEIGHT;
        int gap = Orders.gapAt(mouseY, ROW_HEIGHT, rows.size());
        int liftedY = mouseY - (ROW_HEIGHT / 2);

        // Gui.drawRect leaves blending off and the colour set; put back what BetterQuesting had.
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT);
        Gui.drawRect(0, sourceY, width, sourceY + ROW_HEIGHT, COLOR_SOURCE_ROW);
        if ((gap != pressedRow) && (gap != pressedRow + 1)) {
            Gui.drawRect(0, (gap * ROW_HEIGHT) - 1, width, (gap * ROW_HEIGHT) + 1, COLOR_DROP_LINE);
        }
        Gui.drawRect(ICON_WIDTH, liftedY, width, liftedY + ROW_HEIGHT, COLOR_LIFTED_ROW);
        font.drawStringWithShadow(
            font.trimStringToWidth(names.get(pressedRow), width - ICON_WIDTH - (2 * TEXT_PADDING)),
            ICON_WIDTH + TEXT_PADDING,
            liftedY + ((ROW_HEIGHT - font.FONT_HEIGHT) / 2) + 1,
            COLOR_LIFTED_TEXT);
        GL11.glPopAttrib();
    }

    private void drop(int from, int y) {
        List<UUID> order = Orders.drop(ChapterOrder.current(), rows, from, Orders.gapAt(y, ROW_HEIGHT, rows.size()));

        if (order != null) {
            ChapterOrder.save(order);
            refreshQueued = true;
            ClientTasks.refreshChaptersNextTick(host);
        }
    }

    private void cancel() {
        pressedRow = -1;
        dragging = false;
    }
}
