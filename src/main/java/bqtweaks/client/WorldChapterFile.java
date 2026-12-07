package bqtweaks.client;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

import javax.annotation.Nullable;

import net.minecraft.client.Minecraft;

import betterquesting.api.questing.IQuestLine;
import betterquesting.api2.utils.QuestTranslation;
import betterquesting.questing.QuestLineDatabase;
import bqtweaks.BQTweaksMod;
import bqtweaks.order.OrderFile;

/**
 * A list of chapters saved for each server or single player world, one file per world in its own folder (named by
 * {@link WorldKeys}). The list of the world the player is in is kept in memory and read again when they join another
 * one.
 */
final class WorldChapterFile {

    private final File directory;
    private final String header;
    private String cachedKey;
    private List<UUID> cached;

    /** @param header the file's first line, a {@code #} comment saying what it is */
    WorldChapterFile(File directory, String header) {
        this.directory = directory;
        this.header = header;
    }

    /** @return the list of the world the player is in, or null if it has none */
    @Nullable
    List<UUID> current() {
        String key = WorldKeys.current(Minecraft.getMinecraft());

        if (key == null) {
            return null;
        }
        if (!key.equals(cachedKey)) {
            cachedKey = key;
            try {
                cached = OrderFile.read(file(key));
            } catch (IOException e) {
                BQTweaksMod.LOG.warn("could not read {}", file(key), e);
                cached = null;
            }
        }
        return cached;
    }

    /** Saves {@code chapters} as the list of the world the player is in. */
    void save(List<UUID> chapters) {
        String key = WorldKeys.current(Minecraft.getMinecraft());

        if (key == null) {
            return;
        }
        cachedKey = key;
        cached = chapters;
        try {
            OrderFile.write(file(key), chapters, WorldChapterFile::name, header);
        } catch (IOException e) {
            BQTweaksMod.LOG.warn("could not save {}", file(key), e);
        }
    }

    /**
     * Deletes the list of the world the player is in.
     *
     * @return false when there was nothing to delete
     */
    boolean delete() {
        String key = WorldKeys.current(Minecraft.getMinecraft());

        if (key == null) {
            return false;
        }
        cachedKey = key;
        cached = null;
        return file(key).delete();
    }

    private File file(String key) {
        return new File(directory, key + ".txt");
    }

    @Nullable
    private static String name(UUID id) {
        IQuestLine chapter = QuestLineDatabase.INSTANCE.get(id);
        return (chapter == null) ? null : QuestTranslation.translateQuestLineName(id, chapter);
    }
}
