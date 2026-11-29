package com.cultivate.chapterorder;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.cultivate.chapterorder.client.ClientSetup;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/**
 * Chapter Order: drag the chapters of the BetterQuesting quest book into your own order.
 *
 * <p>
 * Client-side only. The order is saved on the player's PC and only changes what their own quest book shows, so the
 * server and its quest files are never touched. {@code acceptableRemoteVersions = "*"} lets it join servers that
 * don't have it.
 * </p>
 */
@Mod(
    modid = ChapterOrderMod.MODID,
    name = "Chapter Order",
    version = Tags.VERSION,
    dependencies = "required-after:betterquesting",
    acceptedMinecraftVersions = "[1.7.10]",
    acceptableRemoteVersions = "*")
public class ChapterOrderMod {

    public static final String MODID = "chapterorder";
    public static final Logger LOG = LogManager.getLogger("ChapterOrder");

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        if (event.getSide()
            .isClient()) {
            ClientSetup.preInit(event.getModConfigurationDirectory());
        }
    }
}
