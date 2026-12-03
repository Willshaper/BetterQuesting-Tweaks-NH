package bqtweaks.config;

import com.gtnewhorizon.gtnhlib.config.Config;

import bqtweaks.BQTweaksMod;

/**
 * Quest book options. GTNHLib turns every field declared in this class into an option, so keep helpers elsewhere.
 */
@Config(modid = BQTweaksMod.MODID, category = "questbook")
public class QuestBookConfig {

    @Config.Comment("Leave chapters whose quests are all done (the ones with a green check mark) out of the chapter list. They still open from quest search, pins and quest links. Also switched by the check mark button under the quest book's Hide Locked Quest Lines button.")
    @Config.DefaultBoolean(false)
    @Config.Name("Hide Completed Quest Lines")
    public static boolean hideCompletedQuestLines = false;

    @Config.Comment("With BetterQuesting's View Mode and Hide Locked Quest Lines both on, the chapter list hides the chapters you couldn't see without View Mode. Inside the chapters, View Mode still shows every quest. Without this, View Mode makes every chapter count as unlocked, so Hide Locked Quest Lines hides nothing.")
    @Config.DefaultBoolean(true)
    @Config.Name("Hide Locked Quest Lines in View Mode")
    public static boolean hideLockedInViewMode = true;
}
