package bqtweaks.client;

import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;

import bqtweaks.BQTweaksMod;
import bqtweaks.config.NeiConfig;
import bqtweaks.config.QuestBookConfig;
import cpw.mods.fml.client.event.ConfigChangedEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Re-reads the config after it is edited in the mod options screen. GTNHLib only re-syncs its own config, so without
 * this the edits would not apply until a restart.
 */
public class ConfigChangeHandler {

    private static int revision;

    /** Changes every time the options are edited, so cached quest slot variants are worked out again. */
    public static int revision() {
        return revision;
    }

    @SubscribeEvent
    public void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (!BQTweaksMod.MODID.equals(event.modID)) {
            return;
        }

        try {
            ConfigurationManager.registerConfig(QuestBookConfig.class);
            ConfigurationManager.registerConfig(NeiConfig.class);
        } catch (ConfigException e) {
            BQTweaksMod.LOG.error("failed to reload the config", e);
        }

        revision++;
    }
}
