package com.cultivate.chapterorder.client;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

import javax.annotation.Nullable;

import net.minecraft.client.Minecraft;

import com.cultivate.chapterorder.ChapterOrderMod;
import com.cultivate.chapterorder.order.OrderFile;

/**
 * The saved chapter orders: one file per server or single player world, in {@code config/chapterorder/}. The order
 * of the world the player is in is kept in memory and read again when they join another one.
 */
public final class OrderStore {

    private static File directory;
    private static String cachedKey;
    private static List<UUID> cached;

    private OrderStore() {}

    static void init(File configDirectory) {
        directory = new File(configDirectory, ChapterOrderMod.MODID);
    }

    /** @return the saved order of the world the player is in, or null if it has none */
    @Nullable
    public static List<UUID> current() {
        String key = WorldKeys.current(Minecraft.getMinecraft());

        if (key == null) {
            return null;
        }
        if (!key.equals(cachedKey)) {
            cachedKey = key;
            try {
                cached = OrderFile.read(file(key));
            } catch (IOException e) {
                ChapterOrderMod.LOG.warn("Could not read {}", file(key), e);
                cached = null;
            }
        }
        return cached;
    }

    /** Saves {@code order} as the order of the world the player is in. */
    public static void save(List<UUID> order, Function<UUID, String> names) {
        String key = WorldKeys.current(Minecraft.getMinecraft());

        if (key == null) {
            return;
        }
        cachedKey = key;
        cached = order;
        try {
            OrderFile.write(file(key), order, names);
        } catch (IOException e) {
            ChapterOrderMod.LOG.warn("Could not save {}", file(key), e);
        }
    }

    /**
     * Forgets the order of the world the player is in, so the server's order is used again.
     *
     * @return false when there was nothing to forget
     */
    public static boolean reset() {
        String key = WorldKeys.current(Minecraft.getMinecraft());

        if (key == null) {
            return false;
        }
        cachedKey = key;
        cached = null;
        return file(key).delete();
    }

    private static File file(String key) {
        return new File(directory, key + ".txt");
    }
}
