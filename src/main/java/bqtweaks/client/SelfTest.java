package bqtweaks.client;

import java.lang.reflect.Method;

import betterquesting.api2.client.gui.panels.content.PanelItemSlot;
import betterquesting.api2.client.gui.resources.textures.ItemTexture;
import betterquesting.api2.client.gui.resources.textures.SlideShowTexture;
import betterquesting.client.gui2.GuiQuestLines;
import bq_standard.client.gui.panels.content.PanelInteractiveItemSlot;
import bqtweaks.BQTweaksMod;
import bqtweaks.client.variants.VariantSlot;
import bqtweaks.mixins.ItemTextureAccessor;
import cpw.mods.fml.common.Loader;

/**
 * Dev-client check (runClient sets {@code -Dbqtweaks.selfTest=true}): loads the hooked BetterQuesting classes
 * at startup instead of when the quest book first opens, and logs whether every mixin applied.
 */
public final class SelfTest {

    private static final String HANDLER_MARK = "bqtweaks$";

    private SelfTest() {}

    public static void run() {
        int failures = 0;

        failures += report(
            "GuiQuestLines chapter list hooks",
            ChapterListHost.class.isAssignableFrom(GuiQuestLines.class));

        if (Loader.isModLoaded("NotEnoughItems")) {
            failures += report("ItemTexture accessor", ItemTextureAccessor.class.isAssignableFrom(ItemTexture.class));
            failures += report("SlideShowTexture frame hook", hasHandler(SlideShowTexture.class));
            failures += report("PanelItemSlot variant hook", VariantSlot.class.isAssignableFrom(PanelItemSlot.class));
            failures += report("PanelInteractiveItemSlot key hook", hasHandler(PanelInteractiveItemSlot.class));
        }

        if (failures == 0) {
            BQTweaksMod.LOG.info("self-test passed: all quest book mixins applied");
        } else {
            BQTweaksMod.LOG.error("self-test failed: {} quest book mixin(s) missing", failures);
        }
    }

    private static boolean hasHandler(Class<?> target) {
        for (Method method : target.getDeclaredMethods()) {
            if (method.getName()
                .contains(HANDLER_MARK)) {
                return true;
            }
        }
        return false;
    }

    private static int report(String what, boolean applied) {
        BQTweaksMod.LOG.info("self-test: {} {}", what, applied ? "applied" : "MISSING");
        return applied ? 0 : 1;
    }
}
