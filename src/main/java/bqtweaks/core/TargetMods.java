package bqtweaks.core;

import com.gtnewhorizon.gtnhmixins.builders.ITargetMod;
import com.gtnewhorizon.gtnhmixins.builders.TargetModBuilder;

public enum TargetMods implements ITargetMod {

    BETTER_QUESTING(new TargetModBuilder().setModId("betterquesting")),
    NEI(new TargetModBuilder().setModId("NotEnoughItems")),
    /** This mod's old name; its jar left in next to this one redirects the same chapter order call. */
    CHAPTER_ORDER(new TargetModBuilder().setModId("chapterorder"));

    private final TargetModBuilder builder;

    TargetMods(TargetModBuilder builder) {
        this.builder = builder;
    }

    @Override
    public TargetModBuilder getBuilder() {
        return this.builder;
    }
}
