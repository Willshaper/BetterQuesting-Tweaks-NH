package bqtweaks.client.variants;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemStack;

import betterquesting.api.utils.BigItemStack;
import betterquesting.api2.client.gui.resources.textures.IGuiTexture;
import bqtweaks.BQTweaksMod;
import bqtweaks.config.NeiConfig;
import bqtweaks.mixins.ItemTextureAccessor;
import codechicken.nei.FavoriteRecipes;
import codechicken.nei.KeyManager;
import codechicken.nei.NEIClientConfig;
import codechicken.nei.NEIClientUtils;
import codechicken.nei.PresetsList;
import codechicken.nei.api.ItemFilter;
import codechicken.nei.api.ItemInfo;

/**
 * Everything this mod asks NEI: what it hides, what is favorited, and NEI's Toggle Favorite key. Only used by the
 * mixins that load when NEI is installed.
 */
public final class NeiVariants {

    /** NEI's "Toggle Favorite" key (Shift + F by default), the one its recipe screen uses on cycling slots. */
    private static final String FAVORITE_ITEM_KEY = "bookmark.favorite_item";

    private static boolean failureLogged;

    private NeiVariants() {}

    /** True when either NEI option is on; with both off, quest slots are left exactly as BetterQuesting draws them. */
    public static boolean filtering() {
        return NeiConfig.skipHiddenItems || NeiConfig.preferFavorites;
    }

    public static boolean isHidden(ItemStack stack) {
        return stack != null && ItemInfo.isHidden(stack);
    }

    /** True for items in an enabled Hide or Remove preset. */
    public static boolean isInHidePreset(ItemStack stack) {
        final ItemFilter shown = PresetsList.getItemFilter();
        return stack != null && shown != null && !shown.matches(stack);
    }

    public static boolean isFavorite(ItemStack stack) {
        return stack != null && NEIClientConfig.favoritesEnabled() && FavoriteRecipes.containsManual(stack);
    }

    /** Changes whenever a favorite is added or removed. */
    public static int favoritesRevision() {
        return FavoriteRecipes.getRevision();
    }

    public static boolean isFavoriteKeyDown() {
        if (!NeiConfig.preferFavorites) {
            return false;
        }

        try {
            return NEIClientConfig.favoritesEnabled()
                && KeyManager.isHashDown(FAVORITE_ITEM_KEY, NEIClientUtils.SHIFT_HASH);
        } catch (RuntimeException e) {
            logFailure(e);
            return false;
        }
    }

    /** Favorites the shown variant, or removes it from the favorites, the same way NEI's recipe screen does. */
    public static boolean toggleFavorite(ItemStack shown) {
        if (shown == null) {
            return false;
        }

        final ItemStack stack = shown.copy();
        stack.stackSize = 1;

        try {
            FavoriteRecipes.toggleFavoriteItem(stack);
            return true;
        } catch (RuntimeException e) {
            logFailure(e);
            return false;
        }
    }

    /** Quest editors keep every variant, so editing a quest still shows what it really accepts. */
    public static boolean isEditorOpen() {
        final GuiScreen screen = Minecraft.getMinecraft().currentScreen;
        return screen != null && screen.getClass()
            .getName()
            .contains(".editors.");
    }

    /** The item behind one slide of an ore dictionary slide show. */
    public static ItemStack stackOfSlide(IGuiTexture slide) {
        final BigItemStack stack = ((ItemTextureAccessor) slide).bqtweaks$getStack();
        return stack == null ? null : stack.getBaseStack();
    }

    static void logFailure(Throwable error) {
        if (!failureLogged) {
            failureLogged = true;
            BQTweaksMod.LOG.error("could not ask nei about a quest slot, showing every variant", error);
        }
    }
}
