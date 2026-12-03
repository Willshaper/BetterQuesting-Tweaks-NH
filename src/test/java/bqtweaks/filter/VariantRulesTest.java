package bqtweaks.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

import org.junit.jupiter.api.Test;

class VariantRulesTest {

    private static final List<String> PLANKS = Arrays.asList("oak", "spruce", "birch", "jungle", "acacia");
    private static final Predicate<String> NONE = item -> false;

    @Test
    void hiddenVariantsAreDropped() {
        assertEquals(
            Arrays.asList("oak", "birch", "acacia"),
            VariantRules.visible(PLANKS, item -> item.equals("spruce") || item.equals("jungle"), NONE));
    }

    @Test
    void hidePresetVariantsAreDropped() {
        assertEquals(
            Arrays.asList("oak", "spruce", "jungle"),
            VariantRules.visible(PLANKS, item -> item.equals("birch"), item -> item.equals("acacia")));
    }

    @Test
    void slotIsNeverEmptiedByHiding() {
        assertEquals(PLANKS, VariantRules.visible(PLANKS, item -> true, NONE));
    }

    @Test
    void presetStepIsSkippedWhenItWouldEmptyTheSlot() {
        assertEquals(
            Collections.singletonList("oak"),
            VariantRules.visible(PLANKS, item -> !item.equals("oak"), item -> item.equals("oak")));
    }

    @Test
    void favoritesAreTheOnlyVariantsCycled() {
        assertEquals(
            Arrays.asList("birch", "acacia"),
            VariantRules.cycle(PLANKS, item -> item.equals("acacia") || item.equals("birch")));
    }

    @Test
    void oneFavoriteStopsTheCycling() {
        assertEquals(Collections.singletonList("oak"), VariantRules.cycle(PLANKS, item -> item.equals("oak")));
    }

    @Test
    void withoutFavoritesEveryVisibleVariantCycles() {
        assertEquals(PLANKS, VariantRules.cycle(PLANKS, NONE));
    }

    @Test
    void favoritesComeFirstInTheValidItemsList() {
        assertEquals(
            Arrays.asList("birch", "acacia", "oak", "spruce", "jungle"),
            VariantRules.favoritesFirst(PLANKS, item -> item.equals("acacia") || item.equals("birch")));
    }

    @Test
    void frameIndexMatchesBetterQuestingsSlideShow() {
        // one variant per second: 0-999 ms is the first, 1000-1999 ms the second, wrapping after the last
        assertEquals(0, VariantRules.frameIndex(999, 3, 1F));
        assertEquals(1, VariantRules.frameIndex(1000, 3, 1F));
        assertEquals(2, VariantRules.frameIndex(2999, 3, 1F));
        assertEquals(0, VariantRules.frameIndex(3000, 3, 1F));
        // half-second interval
        assertEquals(3, VariantRules.frameIndex(1500, 4, 0.5F));
    }
}
