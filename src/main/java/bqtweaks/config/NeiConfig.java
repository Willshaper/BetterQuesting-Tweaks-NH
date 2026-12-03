package bqtweaks.config;

import com.gtnewhorizon.gtnhlib.config.Config;

import bqtweaks.BQTweaksMod;

/**
 * Options for quest item slots that cycle through several items, such as "any planks". They need NEI and do nothing
 * without it. GTNHLib turns every field declared in this class into an option, so keep helpers elsewhere.
 */
@Config(modid = BQTweaksMod.MODID, category = "nei")
public class NeiConfig {

    @Config.Comment("Quest item slots skip the items NEI hides (hidden items and enabled Hide presets), the same way NEI's recipe screen does. A slot never ends up empty.")
    @Config.DefaultBoolean(true)
    @Config.Name("Skip NEI Hidden Items")
    public static boolean skipHiddenItems = true;

    @Config.Comment("When a quest item slot can take one of your NEI favorites, it shows only the favorites. NEI's Toggle Favorite key (Shift + F) works on these slots, and the Shift + click list puts favorites first.")
    @Config.DefaultBoolean(true)
    @Config.Name("Prefer NEI Favorites")
    public static boolean preferFavorites = true;
}
