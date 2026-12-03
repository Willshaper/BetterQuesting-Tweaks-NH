package bqtweaks.filter;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Which variants a quest slot shows. These are the rules NEI uses for the item slots on its recipe screen
 * ({@code PositionedStack.getFilteredPermutations} and {@code RecipeGroup.FilteredSlot}), kept free of Minecraft
 * classes so they can be tested on their own.
 */
public final class VariantRules {

    private VariantRules() {}

    /**
     * Drops the variants NEI hides, then the ones in an enabled Hide preset. A step that would leave nothing is
     * skipped, so a slot is never empty. The order is kept.
     */
    public static <T> List<T> visible(List<T> variants, Predicate<? super T> hidden,
        Predicate<? super T> inHidePreset) {
        return dropUnlessEmpty(dropUnlessEmpty(variants, hidden), inHidePreset);
    }

    /** The variants a slot cycles through: only the favorites when any of them is favorited, otherwise all of them. */
    public static <T> List<T> cycle(List<T> visible, Predicate<? super T> favorite) {
        if (visible.size() < 2) {
            return new ArrayList<>(visible);
        }

        final List<T> favorites = matching(visible, favorite, true);
        return favorites.isEmpty() ? new ArrayList<>(visible) : favorites;
    }

    /** Favorited variants first, then the rest, each group in its original order. */
    public static <T> List<T> favoritesFirst(List<T> visible, Predicate<? super T> favorite) {
        final List<T> sorted = matching(visible, favorite, true);
        sorted.addAll(matching(visible, favorite, false));
        return sorted;
    }

    /**
     * BetterQuesting's slide-show frame at the given time, where each of {@code count} variants shows for
     * {@code interval} seconds. Same formula as {@code PanelItemSlot} and {@code SlideShowTexture}, so a slot's icon
     * and its tooltip stay on the same variant.
     */
    public static int frameIndex(long millis, int count, float interval) {
        final int index = (int) Math.floor(((millis / 1000D) % (count * interval)) / interval);
        return Math.max(0, Math.min(index, count - 1));
    }

    private static <T> List<T> dropUnlessEmpty(List<T> items, Predicate<? super T> drop) {
        final List<T> kept = matching(items, drop, false);
        return kept.isEmpty() ? new ArrayList<>(items) : kept;
    }

    private static <T> List<T> matching(List<T> items, Predicate<? super T> test, boolean wanted) {
        final List<T> result = new ArrayList<>();

        for (T item : items) {
            if (test.test(item) == wanted) {
                result.add(item);
            }
        }

        return result;
    }
}
