package bqtweaks.client.variants;

import java.util.List;

import betterquesting.api.utils.BigItemStack;

/** Added to BetterQuesting's {@code PanelItemSlot} by {@code MixinPanelItemSlot}. */
public interface VariantSlot {

    /** The slot's variants without the ones NEI hides, favorites first. */
    List<BigItemStack> bqtweaks$visibleVariants();
}
