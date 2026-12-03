package bqtweaks.mixins;

import java.util.Arrays;
import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import betterquesting.api2.client.gui.resources.textures.IGuiTexture;
import betterquesting.api2.client.gui.resources.textures.ItemTexture;
import betterquesting.api2.client.gui.resources.textures.OreDictTexture;
import betterquesting.api2.client.gui.resources.textures.SlideShowTexture;
import bqtweaks.client.variants.NeiVariants;
import bqtweaks.client.variants.VariantCache;
import bqtweaks.filter.VariantRules;

/**
 * The cycling icons: quest slots, quest icons, bookmarks and search results all draw ore dictionary and wildcard items
 * as an {@link OreDictTexture}, a slide show of one {@link ItemTexture} per variant.
 */
@Mixin(value = SlideShowTexture.class, remap = false)
public abstract class MixinSlideShowTexture {

    @Shadow
    @Final
    private IGuiTexture[] slides;

    @Shadow
    @Final
    private float interval;

    @Unique
    private VariantCache<IGuiTexture> bqtweaks$cache;

    @Unique
    private Boolean bqtweaks$itemSlides;

    @Inject(method = "getCurrentFrame", at = @At("HEAD"), cancellable = true)
    private void bqtweaks$showFilteredFrame(CallbackInfoReturnable<IGuiTexture> cir) {
        if (this.slides.length < 2 || !NeiVariants.filtering()
            || !bqtweaks$isItemSlideShow()
            || NeiVariants.isEditorOpen()) {
            return;
        }

        if (this.bqtweaks$cache == null) {
            this.bqtweaks$cache = new VariantCache<>(Arrays.asList(this.slides), NeiVariants::stackOfSlide);
        }

        final List<IGuiTexture> frames = this.bqtweaks$cache.cycle();

        if (frames.size() < this.slides.length) {
            cir.setReturnValue(
                frames.get(VariantRules.frameIndex(System.currentTimeMillis(), frames.size(), this.interval)));
        }
    }

    @Unique
    private boolean bqtweaks$isItemSlideShow() {
        if (this.bqtweaks$itemSlides == null) {
            boolean items = (Object) this instanceof OreDictTexture;

            for (IGuiTexture slide : this.slides) {
                items &= slide instanceof ItemTexture;
            }

            this.bqtweaks$itemSlides = items;
        }

        return this.bqtweaks$itemSlides;
    }
}
