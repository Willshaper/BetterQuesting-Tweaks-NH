package bqtweaks.client;

import java.io.File;
import java.util.List;
import java.util.UUID;

import javax.annotation.Nullable;

import bqtweaks.BQTweaksMod;
import cpw.mods.fml.common.Loader;

/** The saved chapter orders: one file per server or single player world, in {@code config/bqtweaks/chapterorder/}. */
public final class OrderStore {

    private static final String HEADER = "# Chapter Order: your own order of the quest book chapters here."
        + " One chapter per line, \"<id>: <name>\"; only the id counts. Delete this file, or run"
        + " /chapterorder reset, to go back to the server's order.";

    private static WorldChapterFile orders;

    private OrderStore() {}

    static void init(File configDirectory) {
        File directory = new File(new File(configDirectory, BQTweaksMod.MODID), "chapterorder");

        // orders saved while this mod was still called Chapter Order, left alone while that jar is still installed
        File oldDirectory = new File(configDirectory, "chapterorder");
        if (oldDirectory.isDirectory() && !directory.exists() && !Loader.isModLoaded("chapterorder")) {
            directory.getParentFile()
                .mkdirs();
            if (!oldDirectory.renameTo(directory)) {
                BQTweaksMod.LOG.warn("could not move the saved chapter orders from {} to {}", oldDirectory, directory);
            }
        }
        orders = new WorldChapterFile(directory, HEADER);
    }

    /** @return the saved order of the world the player is in, or null if it has none */
    @Nullable
    public static List<UUID> current() {
        return orders.current();
    }

    /** Saves {@code order} as the order of the world the player is in. */
    public static void save(List<UUID> order) {
        orders.save(order);
    }

    /**
     * Forgets the order of the world the player is in, so the server's order is used again.
     *
     * @return false when there was nothing to forget
     */
    public static boolean reset() {
        return orders.delete();
    }
}
