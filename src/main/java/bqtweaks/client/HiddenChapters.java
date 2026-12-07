package bqtweaks.client;

import java.io.File;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import bqtweaks.BQTweaksMod;
import bqtweaks.order.Orders;

/**
 * The chapters the player hid from the quest book's chapter list: one file per server or single player world, in
 * {@code config/bqtweaks/hiddenchapters/}. While the list's Lock Tray is locked they are left out of it; while it is
 * unlocked they are listed, dimmed, so they can be shown again.
 */
public final class HiddenChapters {

    private static final String HEADER = "# BetterQuesting Tweaks: the chapters you hid from the quest book's chapter"
        + " list here. One chapter per line, \"<id>: <name>\"; only the id counts. Delete this file, or run"
        + " /chapterorder unhide, to show them all again.";

    private static WorldChapterFile hidden;

    private HiddenChapters() {}

    static void init(File configDirectory) {
        hidden = new WorldChapterFile(new File(new File(configDirectory, BQTweaksMod.MODID), "hiddenchapters"), HEADER);
    }

    /** @return the chapters hidden in the world the player is in */
    public static Set<UUID> current() {
        List<UUID> saved = hidden.current();
        return (saved == null) ? Collections.emptySet() : new HashSet<>(saved);
    }

    /** Hides the chapter in the world the player is in, or shows it again if it is hidden. */
    public static void toggle(UUID id) {
        List<UUID> saved = hidden.current();
        List<UUID> next = Orders
            .toggle((saved == null) ? Collections.emptyList() : saved, id, ChapterOrder.current());

        if (next.isEmpty()) {
            hidden.delete();
        } else {
            hidden.save(next);
        }
    }

    /**
     * Shows every hidden chapter again in the world the player is in.
     *
     * @return false when no chapter was hidden
     */
    public static boolean showAll() {
        return hidden.delete();
    }
}
