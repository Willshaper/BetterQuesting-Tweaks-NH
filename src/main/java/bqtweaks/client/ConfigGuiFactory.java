package bqtweaks.client;

import net.minecraft.client.gui.GuiScreen;

import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.SimpleGuiConfig;
import com.gtnewhorizon.gtnhlib.config.SimpleGuiFactory;

import bqtweaks.BQTweaksMod;
import bqtweaks.config.NeiConfig;
import bqtweaks.config.QuestBookConfig;

/** Adds a Config button for BetterQuesting Tweaks to the mod list. */
public class ConfigGuiFactory implements SimpleGuiFactory {

    @Override
    public Class<? extends GuiScreen> mainConfigGuiClass() {
        return ConfigScreen.class;
    }

    public static class ConfigScreen extends SimpleGuiConfig {

        public ConfigScreen(GuiScreen parent) throws ConfigException {
            super(parent, BQTweaksMod.MODID, "BetterQuesting Tweaks", QuestBookConfig.class, NeiConfig.class);
        }
    }
}
