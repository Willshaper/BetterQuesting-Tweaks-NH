package bqtweaks.client.variants;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

import net.minecraft.item.ItemStack;

import bqtweaks.client.ConfigChangeHandler;
import bqtweaks.config.NeiConfig;
import bqtweaks.filter.VariantRules;

/**
 * The filtered variants of one quest slot or slide show. Rebuilt when a favorite changes, when the options change, when
 * the slot gets new variants, and every few seconds in case NEI's hide list changed while the quest book stayed open.
 */
public final class VariantCache<T> {

    private static final long MAX_AGE_MILLIS = 5000;

    private final List<T> source;
    private final Function<? super T, ItemStack> stackOf;
    private List<T> cycle;
    private List<T> favoritesFirst;
    private int revision;
    private int optionsRevision;
    private long builtAt;

    /** {@code source} is read again on every rebuild, so it may be a list the slot refills. */
    public VariantCache(List<T> source, Function<? super T, ItemStack> stackOf) {
        this.source = source;
        this.stackOf = stackOf;
    }

    public void invalidate() {
        this.cycle = null;
        this.favoritesFirst = null;
    }

    /**
     * The variants to cycle through: NEI-hidden ones dropped, and only the favorites if any is favorited, each as far
     * as its option is on.
     */
    public List<T> cycle() {
        refresh();
        return this.cycle;
    }

    /** NEI-hidden variants dropped, favorites first (as the options say): the list a "valid items" popup shows. */
    public List<T> favoritesFirst() {
        refresh();
        return this.favoritesFirst;
    }

    private void refresh() {
        final long now = System.currentTimeMillis();
        final int options = ConfigChangeHandler.revision();
        int favorites;

        try {
            favorites = NeiVariants.favoritesRevision();
        } catch (RuntimeException e) {
            // NEI can't be asked; the rebuild below fails the same way and falls back to every variant
            NeiVariants.logFailure(e);
            favorites = this.revision;
        }

        if (this.cycle != null && favorites == this.revision
            && options == this.optionsRevision
            && (now - this.builtAt) < MAX_AGE_MILLIS) {
            return;
        }

        this.revision = favorites;
        this.optionsRevision = options;
        this.builtAt = now;

        final boolean skipHidden = NeiConfig.skipHiddenItems;
        final boolean preferFavorites = NeiConfig.preferFavorites;

        try {
            final Predicate<T> favorite = item -> preferFavorites
                && NeiVariants.isFavorite(this.stackOf.apply(item));
            final List<T> visible = VariantRules.visible(
                this.source,
                item -> skipHidden && NeiVariants.isHidden(this.stackOf.apply(item)),
                item -> skipHidden && NeiVariants.isInHidePreset(this.stackOf.apply(item)));

            this.cycle = VariantRules.cycle(visible, favorite);
            this.favoritesFirst = VariantRules.favoritesFirst(visible, favorite);
        } catch (RuntimeException e) {
            NeiVariants.logFailure(e);
            this.cycle = new ArrayList<>(this.source);
            this.favoritesFirst = this.cycle;
        }
    }
}
