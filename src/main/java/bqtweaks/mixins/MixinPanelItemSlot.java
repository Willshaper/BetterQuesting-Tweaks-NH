package bqtweaks.mixins;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import betterquesting.api.utils.BigItemStack;
import betterquesting.api2.client.gui.panels.content.PanelItemSlot;
import bqtweaks.client.variants.NeiVariants;
import bqtweaks.client.variants.VariantCache;
import bqtweaks.client.variants.VariantSlot;

/**
 * Filters a quest slot's own variant list in place and keeps the full list on the side. Everything that reads the
 * list (the variant the slot hands out, its tooltip, also when another mod replaces {@code getTooltip}) then follows
 * NEI without being hooked itself. The slot's icon is filtered by the same rules in {@link MixinSlideShowTexture}.
 */
@Mixin(value = PanelItemSlot.class, remap = false)
public abstract class MixinPanelItemSlot implements VariantSlot {

    @Shadow
    @Final
    protected List<BigItemStack> oreVariants;

    /** Every variant BetterQuesting found; {@code oreVariants} holds only the ones to show. */
    @Unique
    private List<BigItemStack> bqtweaks$allVariants;

    @Unique
    private VariantCache<BigItemStack> bqtweaks$cache;

    /** The list last written into {@code oreVariants}, to notice when the cache was rebuilt. */
    @Unique
    private List<BigItemStack> bqtweaks$applied;

    @Unique
    private boolean bqtweaks$updating;

    @Inject(method = "updateOreStacks", at = @At("HEAD"))
    private void bqtweaks$beforeVariantsUpdate(CallbackInfo ci) {
        // BetterQuesting reads the stored value while it refills the list, so leave the list alone until it is done
        this.bqtweaks$updating = true;
    }

    @Inject(method = "updateOreStacks", at = @At("RETURN"))
    private void bqtweaks$afterVariantsUpdate(CallbackInfo ci) {
        this.bqtweaks$updating = false;

        // oreVariants is still null while the constructor runs
        if (this.oreVariants == null) {
            return;
        }

        if (this.bqtweaks$allVariants == null) {
            this.bqtweaks$allVariants = new ArrayList<>();
            this.bqtweaks$cache = new VariantCache<>(
                this.bqtweaks$allVariants,
                BigItemStack::getBaseStack);
        }

        this.bqtweaks$allVariants.clear();
        this.bqtweaks$allVariants.addAll(this.oreVariants);
        this.bqtweaks$cache.invalidate();
        this.bqtweaks$applied = null;
        bqtweaks$applyFilter();
    }

    @Inject(method = "getStoredValue", at = @At("HEAD"))
    private void bqtweaks$refreshVariants(CallbackInfoReturnable<BigItemStack> cir) {
        if (!this.bqtweaks$updating) {
            bqtweaks$applyFilter();
        }
    }

    @Override
    public List<BigItemStack> bqtweaks$visibleVariants() {
        if (this.bqtweaks$allVariants == null || this.bqtweaks$allVariants.size() < 2
            || !NeiVariants.filtering()) {
            return this.oreVariants;
        }

        return this.bqtweaks$cache.favoritesFirst();
    }

    /** Writes the variants to show into {@code oreVariants} when they changed. */
    @Unique
    private void bqtweaks$applyFilter() {
        if (this.bqtweaks$allVariants == null || this.bqtweaks$allVariants.size() < 2) {
            return;
        }

        // with both NEI options off, or in an editor, the slot gets its full list back
        final List<BigItemStack> shown = !NeiVariants.filtering() || NeiVariants.isEditorOpen()
            ? this.bqtweaks$allVariants
            : this.bqtweaks$cache.cycle();

        if (shown != this.bqtweaks$applied) {
            this.bqtweaks$applied = shown;
            this.oreVariants.clear();
            this.oreVariants.addAll(shown);
        }
    }
}
