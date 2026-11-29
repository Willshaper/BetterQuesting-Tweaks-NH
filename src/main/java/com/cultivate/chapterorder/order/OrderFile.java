package com.cultivate.chapterorder.order;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.regex.Pattern;

import javax.annotation.Nullable;

/**
 * Reads and writes an order file. It has one chapter per line, {@code <id>: <name>}, the same layout as
 * BetterQuesting's own {@code QuestLinesOrder.txt}. Only the id counts; the name is there to make the file readable.
 * Blank lines, lines starting with {@code #} and lines without a valid id are skipped.
 *
 * <p>
 * The id is BetterQuesting's: the UUID's 16 bytes in URL-safe Base64, as in {@code UuidConverter}.
 * </p>
 */
public final class OrderFile {

    private static final Pattern FORMATTING = Pattern.compile("\u00a7.");
    private static final String HEADER = "# Chapter Order: your own order of the quest book chapters here."
        + " One chapter per line, \"<id>: <name>\"; only the id counts. Delete this file, or run"
        + " /chapterorder reset, to go back to the server's order.";

    private OrderFile() {}

    /** @return the order in {@code file}, or null if there is no such file */
    @Nullable
    public static List<UUID> read(File file) throws IOException {
        if (!file.isFile()) {
            return null;
        }
        return parse(Files.readAllLines(file.toPath(), StandardCharsets.UTF_8));
    }

    public static void write(File file, List<UUID> order, Function<UUID, String> names) throws IOException {
        File parent = file.getParentFile();

        if ((parent != null) && !parent.isDirectory() && !parent.mkdirs()) {
            throw new IOException("Could not create " + parent);
        }
        Files.write(file.toPath(), format(order, names), StandardCharsets.UTF_8);
    }

    static List<UUID> parse(List<String> lines) {
        List<UUID> order = new ArrayList<>(lines.size());

        for (String line : lines) {
            String id = line.trim();
            int colon = id.indexOf(':');

            if (colon >= 0) {
                id = id.substring(0, colon)
                    .trim();
            }
            if (id.isEmpty() || id.startsWith("#")) {
                continue;
            }
            try {
                order.add(decode(id));
            } catch (IllegalArgumentException ignored) {
                // Not an id: skip the line.
            }
        }
        return order;
    }

    static List<String> format(List<UUID> order, Function<UUID, String> names) {
        List<String> lines = new ArrayList<>(order.size() + 1);

        lines.add(HEADER);
        for (UUID id : order) {
            String name = names.apply(id);

            name = (name == null) ? ""
                : FORMATTING.matcher(name)
                    .replaceAll("")
                    .replaceAll("[\\r\\n]+", " ")
                    .trim();
            lines.add(encode(id) + ": " + name);
        }
        return lines;
    }

    static String encode(UUID id) {
        ByteBuffer bytes = ByteBuffer.allocate(16);

        bytes.putLong(id.getMostSignificantBits());
        bytes.putLong(id.getLeastSignificantBits());
        return Base64.getUrlEncoder()
            .encodeToString(bytes.array());
    }

    /** @throws IllegalArgumentException when {@code text} is not an id */
    static UUID decode(String text) {
        byte[] bytes = Base64.getUrlDecoder()
            .decode(text);

        if (bytes.length != 16) {
            throw new IllegalArgumentException("Not a 16 byte id: " + text);
        }
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        return new UUID(buffer.getLong(), buffer.getLong());
    }
}
