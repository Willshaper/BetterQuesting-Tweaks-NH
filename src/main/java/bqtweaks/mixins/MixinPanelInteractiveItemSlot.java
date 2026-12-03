package bqtweaks.mixins;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import betterquesting.api.utils.BigItemStack;
import betterquesting.api2.client.gui.panels.content.PanelItemSlot;
import bq_standard.client.gui.panels.content.PanelInteractiveItemSlot;
import bqtweaks.client.variants.NeiVariants;
import bqtweaks.client.variants.VariantSlot;

/**
 * Task and reward slots: BetterQuesting passes the keys typed over them to NEI, and Shift + click opens a list of the
 * valid items.
 */
@Mixin(value = PanelInteractiveItemSlot.class, remap = false)
public abstract class MixinPanelInteractiveItemSlot {

    @Shadow
    private boolean isMouseHovered;

    @Shadow
    private void playClickSound() {
        throw new AssertionError();
    }

    /** NEI's Toggle Favorite key on a slot with two or more variants, as on NEI's own recipe screen. */
    @Inject(method = "onKeyTyped", at = @At("HEAD"), cancellable = true)
    private void bqtweaks$toggleFavorite(char typedChar, int keyCode, CallbackInfoReturnable<Boolean> cir) {
        if (!this.isMouseHovered || NeiVariants.isEditorOpen() || !NeiVariants.isFavoriteKeyDown()) {
            return;
        }

        final PanelItemSlot slot = (PanelItemSlot) (Object) this;
        final List<BigItemStack> variants = ((VariantSlot) slot).bqtweaks$visibleVariants();
        final BigItemStack shown = slot.getStoredValue();

        if (variants != null && variants.size() > 1
            && shown != null
            && NeiVariants.toggleFavorite(shown.getBaseStack())) {
            playClickSound();
            cir.setReturnValue(true);
        }
    }

    @ModifyArg(
        method = "onMouseClick",
        at = @At(
            value = "INVOKE",
            target = "Lbetterquesting/api2/client/gui/popups/PopItemList;<init>(Ljava/lang/String;Ljava/util/List;)V"),
        index = 1)
    private List<BigItemStack> bqtweaks$listVisibleVariants(List<BigItemStack> variants) {
        final List<BigItemStack> visible = ((VariantSlot) (Object) this).bqtweaks$visibleVariants();
        // a copy, so the popup can't change the slot's cached list
        return visible == null ? variants : new ArrayList<>(visible);
    }
}
