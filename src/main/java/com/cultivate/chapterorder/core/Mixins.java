package com.cultivate.chapterorder.core;

import com.gtnewhorizon.gtnhmixins.builders.IMixins;
import com.gtnewhorizon.gtnhmixins.builders.MixinBuilder;

public enum Mixins implements IMixins {

    QUEST_BOOK_CHAPTER_ORDER(new MixinBuilder("The player's own chapter order in the quest book, with drag to move")
        .addClientMixins("MixinGuiQuestLines")
        .setPhase(Phase.LATE)
        .addRequiredMod(TargetMods.BETTER_QUESTING));

    private final MixinBuilder builder;

    Mixins(MixinBuilder builder) {
        this.builder = builder;
    }

    @Override
    public MixinBuilder getBuilder() {
        return this.builder;
    }
}
