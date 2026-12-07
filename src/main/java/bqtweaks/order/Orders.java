package bqtweaks.order;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.Nullable;

/**
 * The ordering rules. They use no Minecraft or BetterQuesting classes, so they can be unit tested.
 */
public final class Orders {

    private Orders() {}

    /**
     * Lays the server's chapters out in the saved order.
     *
     * <p>
     * Saved chapters the server no longer has are dropped. A chapter the server has but the saved order lacks (one
     * added after the order was saved) goes right after the chapter it follows on the server, or first if it is first
     * there.
     * </p>
     *
     * @param server every chapter, in the server's order
     * @param saved  the saved order
     * @return every chapter of {@code server}, each once
     */
    public static <T> List<T> merge(List<T> server, List<T> saved) {
        Set<T> known = new HashSet<>(server);
        Set<T> placed = new HashSet<>();
        List<T> result = new ArrayList<>(server.size());
        T previous = null;

        for (T id : saved) {
            if (known.contains(id) && placed.add(id)) {
                result.add(id);
            }
        }
        for (T id : server) {
            if (placed.add(id)) {
                result.add(previous == null ? 0 : result.indexOf(previous) + 1, id);
            }
            previous = id;
        }
        return result;
    }

    /**
     * Moves {@code moved} right before {@code anchor}, or right after it when {@code after} is true.
     *
     * @return a new list, unchanged if either one is missing or they are the same
     */
    public static <T> List<T> move(List<T> order, T moved, T anchor, boolean after) {
        List<T> result = new ArrayList<>(order);

        if (moved.equals(anchor) || !result.contains(anchor) || !result.remove(moved)) {
            return result;
        }
        result.add(result.indexOf(anchor) + (after ? 1 : 0), moved);
        return result;
    }

    /**
     * The full order after a row of the chapter list is dropped into a gap of that list. Gap {@code k} is the line just
     * above row {@code k}, so the gaps run from 0 (above the first row) to {@code rows.size()} (below the last).
     *
     * @param order the full order, which also holds the chapters the list doesn't show
     * @param rows  the chapters the list shows, top to bottom
     * @param from  the row that was dragged
     * @param gap   the gap it was dropped in
     * @return the new full order, or null when the drop leaves the order as it is
     */
    @Nullable
    public static <T> List<T> drop(List<T> order, List<T> rows, int from, int gap) {
        if ((from < 0) || (from >= rows.size()) || (gap < 0) || (gap > rows.size()) || (gap == from)
            || (gap == from + 1)) {
            return null;
        }
        if (gap < rows.size()) {
            return move(order, rows.get(from), rows.get(gap), false);
        }
        return move(order, rows.get(from), rows.get(rows.size() - 1), true);
    }

    /**
     * Hides a chapter, or shows it again if it is hidden.
     *
     * @param hidden the hidden chapters
     * @param id     the chapter to hide or show
     * @param order  every chapter, in the order the player sees them
     * @return the new hidden chapters, in {@code order}'s order, followed by any {@code order} lacks
     */
    public static <T> List<T> toggle(List<T> hidden, T id, List<T> order) {
        Set<T> remaining = new LinkedHashSet<>(hidden);
        List<T> result = new ArrayList<>(remaining.size() + 1);

        if (!remaining.remove(id)) {
            remaining.add(id);
        }
        for (T chapter : order) {
            if (remaining.remove(chapter)) {
                result.add(chapter);
            }
        }
        result.addAll(remaining);
        return result;
    }

    /**
     * @param y         a height inside the list, 0 being the top of the first row
     * @param rowHeight the height of one row
     * @param rows      how many rows the list has
     * @return the gap nearest to {@code y}
     */
    public static int gapAt(int y, int rowHeight, int rows) {
        return Math.max(0, Math.min(rows, Math.floorDiv(y + rowHeight / 2, rowHeight)));
    }
}
