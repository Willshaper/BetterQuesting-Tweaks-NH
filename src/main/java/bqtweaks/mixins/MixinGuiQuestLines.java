package bqtweaks.mixins;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.entity.player.EntityPlayer;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;

import betterquesting.api.questing.IQuest;
import betterquesting.api.questing.IQuestLine;
import betterquesting.api.storage.BQ_Settings;
import betterquesting.api2.client.gui.controls.PanelButtonStorage;
import betterquesting.api2.client.gui.panels.CanvasTextured;
import betterquesting.api2.client.gui.panels.lists.CanvasScrolling;
import betterquesting.api2.utils.Tuple2;
import betterquesting.client.gui2.GuiQuestLines;
import betterquesting.questing.QuestLineDatabase;
import bqtweaks.client.ChapterDragPanel;
import bqtweaks.client.ChapterHideButtons;
import bqtweaks.client.ChapterListHost;
import bqtweaks.client.ChapterOrder;
import bqtweaks.client.HiddenChapters;
import bqtweaks.client.HideCompletedButton;
import bqtweaks.client.QuestVisibility;
import bqtweaks.config.QuestBookConfig;
import bqtweaks.filter.ChapterRows;

/**
 * The quest book screen.
 * <ul>
 * <li>Its chapter list reads the chapter order in {@code refreshChapterVisibility}, and {@code selectFirstQuestLine}
 * picks the first chapter for a new player; both get the player's order instead.</li>
 * <li>{@code refreshChapterVisibility} also decides which chapters are locked: none of their quests shown. View Mode
 * shows every quest, so with it on no chapter is locked. With View Mode and Hide Locked Quest Lines both on, the
 * chapters are judged by the quests shown without View Mode instead.</li>
 * <li>{@code buildChapterList} lays out the rows from {@code visChapters}. Completed chapters, and while the Lock Tray
 * is locked the chapters the player hid, are taken out of that list while the rows are laid out and put back after,
 * because the quest book's total completion is worked out from the same list. The drag panel is added on top of the
 * rows. While the Lock Tray is unlocked, chapters can be dragged, and every row gets an eye button to hide or show
 * its chapter, with the hidden ones dimmed.</li>
 * <li>{@code initPanel} builds the left button column; the Hide Completed Quest Lines button goes right under
 * BetterQuesting's Hide Locked Quest Lines button.</li>
 * </ul>
 * Opening a chapter never goes through the chapter list (quest search, pins and quest links open it directly), so a
 * hidden chapter still opens from those.
 */
@Mixin(value = GuiQuestLines.class, remap = false)
public abstract class MixinGuiQuestLines implements ChapterListHost {

    /** BetterQuesting's left button column: one button every 16 pixels. */
    @Unique
    private static final int BUTTON_HEIGHT = 16;

    @Shadow
    private CanvasScrolling cvLines;

    @Shadow
    @Final
    private List<PanelButtonStorage<Map.Entry<UUID, IQuestLine>>> btnListRef;

    @Shadow
    @Final
    private List<Tuple2<Map.Entry<UUID, IQuestLine>, Integer>> visChapters;

    /** The Lock Tray button's state; its click flips this without rebuilding the screen. */
    @Shadow
    private static boolean trayLock;

    @Shadow
    private void refreshChapterVisibility() {}

    /** Every chapter row while the hidden and completed ones are taken out of {@code visChapters}. */
    @Unique
    private List<Tuple2<Map.Entry<UUID, IQuestLine>, Integer>> bqtweaks$allChapters;

    /** The Lock Tray was unlocked when the list was last built: hidden chapters are listed, with the eye buttons. */
    @Unique
    private boolean bqtweaks$arranging;

    /** The chapters the player hid, as of the last time the list was built. */
    @Unique
    private Set<UUID> bqtweaks$hidden = Collections.emptySet();

    @Unique
    private boolean bqtweaks$hideButtonAdded;

    @Redirect(
        method = { "refreshChapterVisibility", "selectFirstQuestLine" },
        at = @At(
            value = "INVOKE",
            target = "Lbetterquesting/questing/QuestLineDatabase;getOrderedEntries()Ljava/util/List;"),
        require = 2)
    private List<Map.Entry<UUID, IQuestLine>> bqtweaks$playerOrder(QuestLineDatabase database) {
        return ChapterOrder.apply(database.getOrderedEntries());
    }

    /** View Mode's "every chapter is shown" step, skipped while locked chapters are judged without View Mode. */
    @ModifyExpressionValue(
        method = "refreshChapterVisibility",
        at = @At(value = "FIELD", target = "Lbetterquesting/api/storage/BQ_Settings;viewMode:Z"),
        require = 0)
    private boolean bqtweaks$viewModeForChapterList(boolean viewMode) {
        return viewMode && !bqtweaks$hideLockedWithoutViewMode();
    }

    @WrapOperation(
        method = "refreshChapterVisibility",
        at = @At(
            value = "INVOKE",
            target = "Lbetterquesting/api2/cache/QuestCache;isQuestShown("
                + "Lbetterquesting/api/questing/IQuest;Ljava/util/UUID;Lnet/minecraft/entity/player/EntityPlayer;)Z"),
        require = 0)
    private boolean bqtweaks$questShownForChapterList(IQuest quest, UUID uuid, EntityPlayer player,
        Operation<Boolean> original) {
        if (bqtweaks$hideLockedWithoutViewMode()) {
            return QuestVisibility.shownWithoutViewMode(quest, uuid, player);
        }

        return original.call(quest, uuid, player);
    }

    /** True while the chapter list should hide the chapters that are locked without View Mode. */
    @Unique
    private static boolean bqtweaks$hideLockedWithoutViewMode() {
        return QuestBookConfig.hideLockedInViewMode && BQ_Settings.viewMode && BQ_Settings.hideLockedQuestLines;
    }

    @Inject(method = "buildChapterList", at = @At("HEAD"))
    private void bqtweaks$takeOutChapters(CallbackInfo ci) {
        boolean hideCompleted = QuestBookConfig.hideCompletedQuestLines;
        boolean arranging = bqtweaks$canReorder();
        Set<UUID> hidden = HiddenChapters.current();

        this.bqtweaks$arranging = arranging;
        this.bqtweaks$hidden = hidden;
        if (!hideCompleted && (arranging || hidden.isEmpty())) {
            return;
        }

        this.bqtweaks$allChapters = new ArrayList<>(this.visChapters);
        this.visChapters.removeIf(
            row -> ChapterRows.leftOut(
                row.getSecond(),
                hidden.contains(
                    row.getFirst()
                        .getKey()),
                hideCompleted,
                arranging));
    }

    @Inject(method = "buildChapterList", at = @At("TAIL"))
    private void bqtweaks$afterChapterList(CallbackInfo ci) {
        if (this.bqtweaks$allChapters != null) {
            this.visChapters.clear();
            this.visChapters.addAll(this.bqtweaks$allChapters);
            this.bqtweaks$allChapters = null;
        }

        ChapterDragPanel.attach(this.cvLines, this.btnListRef, this, this.bqtweaks$arranging);
        if (this.bqtweaks$arranging) {
            ChapterHideButtons.attach(this.cvLines, this.btnListRef, this.bqtweaks$hidden, this);
        }
    }

    @Inject(method = "initPanel", at = @At("HEAD"))
    private void bqtweaks$beforeButtons(CallbackInfo ci) {
        this.bqtweaks$hideButtonAdded = false;
    }

    /**
     * Right after BetterQuesting adds its Hide Locked Quest Lines button, where it checks whether to add its View Mode
     * button. The buttons after it move down one row.
     */
    @Inject(
        method = "initPanel",
        at = @At(value = "FIELD", target = "Lbetterquesting/api/storage/BQ_Settings;viewModeBtn:Z"),
        require = 0)
    private void bqtweaks$addHideCompletedButton(CallbackInfo ci, @Local CanvasTextured cvBackground,
        @Local(name = "yOff") LocalIntRef yOff) {
        cvBackground.addPanel(HideCompletedButton.create(yOff.get(), this::bqtweaks$refreshQuestBook));
        yOff.set(yOff.get() + BUTTON_HEIGHT);
        this.bqtweaks$hideButtonAdded = true;
    }

    /** If a BetterQuesting update moved its buttons around, the button goes at the bottom of the column instead. */
    @Inject(method = "initPanel", at = @At("TAIL"), require = 0)
    private void bqtweaks$addHideCompletedButtonAtBottom(CallbackInfo ci, @Local CanvasTextured cvBackground,
        @Local(name = "yOff") int yOff) {
        if (!this.bqtweaks$hideButtonAdded) {
            // yOff is still the last button's row
            cvBackground.addPanel(HideCompletedButton.create(yOff + BUTTON_HEIGHT, this::bqtweaks$refreshQuestBook));
        }
    }

    @Unique
    private void bqtweaks$refreshQuestBook() {
        ((GuiQuestLines) (Object) this).refreshGui();
    }

    @Override
    public void bqtweaks$refreshChapters() {
        refreshChapterVisibility();
    }

    @Override
    public boolean bqtweaks$canReorder() {
        return !trayLock;
    }
}
