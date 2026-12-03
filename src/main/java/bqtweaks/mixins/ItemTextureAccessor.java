package bqtweaks.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import betterquesting.api.utils.BigItemStack;
import betterquesting.api2.client.gui.resources.textures.ItemTexture;

@Mixin(value = ItemTexture.class, remap = false)
public interface ItemTextureAccessor {

    @Accessor("stack")
    BigItemStack bqtweaks$getStack();
}
