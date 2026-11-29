package com.cultivate.chapterorder.mixins;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.cultivate.chapterorder.client.ChapterDragPanel;
import com.cultivate.chapterorder.client.ChapterListHost;
import com.cultivate.chapterorder.client.ChapterOrder;

import betterquesting.api.questing.IQuestLine;
import betterquesting.api2.client.gui.controls.PanelButtonStorage;
import betterquesting.api2.client.gui.panels.lists.CanvasScrolling;
import betterquesting.client.gui2.GuiQuestLines;
import betterquesting.questing.QuestLineDatabase;

/**
 * The quest book screen. Its chapter list reads the chapter order in {@code refreshChapterVisibility}, and
 * {@code selectFirstQuestLine} picks the first chapter for a new player; both get the player's order instead.
 * {@code buildChapterList} lays out the rows, and the drag panel is added on top of them. Dragging only works while
 * the Lock Tray button is unlocked.
 */
@Mixin(value = GuiQuestLines.class, remap = false)
public abstract class MixinGuiQuestLines implements ChapterListHost {

    @Shadow
    private CanvasScrolling cvLines;

    @Shadow
    @Final
    private List<PanelButtonStorage<Map.Entry<UUID, IQuestLine>>> btnListRef;

    /** The Lock Tray button's state; its click flips this without rebuilding the screen. */
    @Shadow
    private static boolean trayLock;

    @Shadow
    private void refreshChapterVisibility() {}

    @Redirect(
        method = { "refreshChapterVisibility", "selectFirstQuestLine" },
        at = @At(
            value = "INVOKE",
            target = "Lbetterquesting/questing/QuestLineDatabase;getOrderedEntries()Ljava/util/List;"),
        require = 2)
    private List<Map.Entry<UUID, IQuestLine>> chapterorder$playerOrder(QuestLineDatabase database) {
        return ChapterOrder.apply(database.getOrderedEntries());
    }

    @Inject(method = "buildChapterList", at = @At("TAIL"))
    private void chapterorder$addDragPanel(CallbackInfo ci) {
        ChapterDragPanel.attach(cvLines, btnListRef, this);
    }

    @Override
    public void chapterorder$refreshChapters() {
        refreshChapterVisibility();
    }

    @Override
    public boolean chapterorder$canReorder() {
        return !trayLock;
    }
}
