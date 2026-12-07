package bqtweaks;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;

import bqtweaks.client.ClientSetup;
import bqtweaks.client.SelfTest;
import bqtweaks.config.NeiConfig;
import bqtweaks.config.QuestBookConfig;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/**
 * BetterQuesting Tweaks: small additions to the BetterQuesting quest book. Chapters can be dragged into your own order,
 * chapters you pick and completed chapters can be hidden from the chapter list, and item slots can follow NEI's hidden
 * items and favorites.
 *
 * <p>
 * Client-side only. Everything is saved on the player's PC and only changes what their own quest book shows, so the
 * server and its quest files are never touched. {@code acceptableRemoteVersions = "*"} lets it join servers that
 * don't have it.
 * </p>
 */
@Mod(
    modid = BQTweaksMod.MODID,
    name = "BetterQuesting Tweaks",
    version = Tags.VERSION,
    dependencies = "required-after:betterquesting;required-after:gtnhlib;after:NotEnoughItems",
    acceptedMinecraftVersions = "[1.7.10]",
    acceptableRemoteVersions = "*",
    guiFactory = "bqtweaks.client.ConfigGuiFactory")
public class BQTweaksMod {

    public static final String MODID = "bqtweaks";
    public static final Logger LOG = LogManager.getLogger("BQTweaks");

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        try {
            ConfigurationManager.registerConfig(QuestBookConfig.class);
            ConfigurationManager.registerConfig(NeiConfig.class);
        } catch (ConfigException e) {
            LOG.error("failed to register the config, using defaults", e);
        }

        if (event.getSide()
            .isClient()) {
            ClientSetup.preInit(event.getModConfigurationDirectory());
        }

        if (Loader.isModLoaded("chapterorder")) {
            LOG.warn(
                "chapter order is installed too, remove its jar: until then this mod leaves the chapter list alone");
        }
    }

    @Mod.EventHandler
    public void loadComplete(FMLLoadCompleteEvent event) {
        if (event.getSide()
            .isClient() && Boolean.getBoolean("bqtweaks.selfTest")) {
            SelfTest.run();
        }
    }
}
