package bqtweaks.order;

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
 * Reads and writes a list of chapters: a chapter order, or the chapters hidden from the chapter list. It has one
 * chapter per line, {@code <id>: <name>}, the same layout as BetterQuesting's own {@code QuestLinesOrder.txt}. Only
 * the id counts; the name is there to make the file readable. Blank lines, lines starting with {@code #} and lines
 * without a valid id are skipped.
 *
 * <p>
 * The id is BetterQuesting's: the UUID's 16 bytes in URL-safe Base64, as in {@code UuidConverter}.
 * </p>
 */
public final class OrderFile {

    private static final Pattern FORMATTING = Pattern.compile("\u00a7.");

    private OrderFile() {}

    /** @return the chapters in {@code file}, or null if there is no such file */
    @Nullable
    public static List<UUID> read(File file) throws IOException {
        if (!file.isFile()) {
            return null;
        }
        return parse(Files.readAllLines(file.toPath(), StandardCharsets.UTF_8));
    }

    /** @param header the first line, a {@code #} comment saying what the file is */
    public static void write(File file, List<UUID> chapters, Function<UUID, String> names, String header)
        throws IOException {
        File parent = file.getParentFile();

        if ((parent != null) && !parent.isDirectory() && !parent.mkdirs()) {
            throw new IOException("Could not create " + parent);
        }
        Files.write(file.toPath(), format(chapters, names, header), StandardCharsets.UTF_8);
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

    static List<String> format(List<UUID> chapters, Function<UUID, String> names, String header) {
        List<String> lines = new ArrayList<>(chapters.size() + 1);

        lines.add(header);
        for (UUID id : chapters) {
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
