package bqtweaks.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

class OrdersTest {

    private static List<String> list(String... ids) {
        return Arrays.asList(ids);
    }

    @Test
    void mergeUsesTheSavedOrder() {
        assertEquals(list("c", "a", "b"), Orders.merge(list("a", "b", "c"), list("c", "a", "b")));
    }

    @Test
    void mergeDropsChaptersTheServerNoLongerHas() {
        assertEquals(list("c", "a"), Orders.merge(list("a", "c"), list("c", "gone", "a")));
    }

    @Test
    void mergePutsANewChapterAfterTheOneItFollowsOnTheServer() {
        // The server added "x" after "b"; the player had moved "b" to the top.
        assertEquals(list("b", "x", "a", "c"), Orders.merge(list("a", "b", "x", "c"), list("b", "a", "c")));
    }

    @Test
    void mergeKeepsNewChaptersTogetherAndFirstOnesFirst() {
        assertEquals(
            list("x", "y", "b", "a", "z", "w"),
            Orders.merge(list("x", "y", "a", "z", "w", "b"), list("b", "a")));
    }

    @Test
    void mergeIgnoresDuplicateSavedIds() {
        assertEquals(list("b", "a"), Orders.merge(list("a", "b"), list("b", "a", "b")));
    }

    @Test
    void mergeWithNothingSavedIsTheServerOrder() {
        assertEquals(list("a", "b", "c"), Orders.merge(list("a", "b", "c"), Collections.<String>emptyList()));
    }

    @Test
    void moveBeforeAndAfter() {
        assertEquals(list("c", "a", "b"), Orders.move(list("a", "b", "c"), "c", "a", false));
        assertEquals(list("b", "c", "a"), Orders.move(list("a", "b", "c"), "a", "c", true));
        assertEquals(list("a", "b", "c"), Orders.move(list("a", "b", "c"), "a", "a", false));
        assertEquals(list("a", "b", "c"), Orders.move(list("a", "b", "c"), "a", "missing", false));
    }

    @Test
    void dropMovesARowUpAndDown() {
        List<String> rows = list("a", "b", "c", "d");

        assertEquals(list("c", "a", "b", "d"), Orders.drop(rows, rows, 2, 0));
        assertEquals(list("b", "c", "a", "d"), Orders.drop(rows, rows, 0, 3));
        assertEquals(list("b", "c", "d", "a"), Orders.drop(rows, rows, 0, 4));
    }

    @Test
    void dropNextToItselfChangesNothing() {
        List<String> rows = list("a", "b", "c");

        assertNull(Orders.drop(rows, rows, 1, 1));
        assertNull(Orders.drop(rows, rows, 1, 2));
        assertNull(Orders.drop(rows, rows, 5, 0));
        assertNull(Orders.drop(rows, rows, 0, 9));
    }

    @Test
    void dropKeepsHiddenChaptersWhereTheyAre() {
        // "h" is hidden from the list; moving "c" above "b" must not move "h".
        List<String> order = list("a", "h", "b", "c");

        assertEquals(list("a", "h", "c", "b"), Orders.drop(order, list("a", "b", "c"), 2, 1));
        // Dropped below the last row: right after "c" in the full order.
        assertEquals(list("h", "b", "c", "a"), Orders.drop(order, list("a", "b", "c"), 0, 3));
    }

    @Test
    void gapAtRoundsToTheNearestLine() {
        assertEquals(0, Orders.gapAt(-40, 16, 5));
        assertEquals(0, Orders.gapAt(7, 16, 5));
        assertEquals(1, Orders.gapAt(8, 16, 5));
        assertEquals(1, Orders.gapAt(23, 16, 5));
        assertEquals(2, Orders.gapAt(24, 16, 5));
        assertEquals(5, Orders.gapAt(500, 16, 5));
    }

    @Test
    void toggleHidesAChapterInThePlayersOrder() {
        assertEquals(list("a", "c"), Orders.toggle(list("c"), "a", list("a", "b", "c")));
    }

    @Test
    void toggleShowsAHiddenChapterAgain() {
        assertEquals(list("c"), Orders.toggle(list("a", "c"), "a", list("a", "b", "c")));
        assertEquals(Collections.emptyList(), Orders.toggle(list("b"), "b", list("a", "b", "c")));
    }

    @Test
    void toggleKeepsHiddenChaptersTheQuestBookLacks() {
        // "gone" is not in the quest book (any more); it stays hidden, after the known ones.
        assertEquals(list("a", "c", "gone"), Orders.toggle(list("gone", "c"), "a", list("a", "b", "c")));
    }
}
