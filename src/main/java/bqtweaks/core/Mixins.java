package bqtweaks.core;

import com.gtnewhorizon.gtnhmixins.builders.IMixins;
import com.gtnewhorizon.gtnhmixins.builders.MixinBuilder;

public enum Mixins implements IMixins {

    QUEST_BOOK_CHAPTER_LIST(
        new MixinBuilder(
            "The player's own chapter order with drag to move, hiding chapters, and the Hide Completed Quest Lines button")
            .addClientMixins("MixinGuiQuestLines")
            .setPhase(Phase.LATE)
            .addRequiredMod(TargetMods.BETTER_QUESTING)
            .addExcludedMod(TargetMods.CHAPTER_ORDER)),

    QUEST_SLOT_VARIANTS(new MixinBuilder("Quest item slots can skip items NEI hides and show only favorited variants")
        .addClientMixins(
            "ItemTextureAccessor",
            "MixinSlideShowTexture",
            "MixinPanelItemSlot",
            "MixinPanelInteractiveItemSlot")
        .setPhase(Phase.LATE)
        .addRequiredMod(TargetMods.BETTER_QUESTING)
        .addRequiredMod(TargetMods.NEI));

    private final MixinBuilder builder;

    Mixins(MixinBuilder builder) {
        this.builder = builder;
    }

    @Override
    public MixinBuilder getBuilder() {
        return this.builder;
    }
}
