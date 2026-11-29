package com.cultivate.chapterorder.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class OrderFileTest {

    /** A chapter id as it appears in GTNH's QuestLinesOrder.txt. */
    private static final String PACK_ID = "_MhG8wvoQ8u1-toVl8VaHQ==";

    @Test
    void idsMatchBetterQuestingsEncoding() {
        UUID id = OrderFile.decode(PACK_ID);

        assertEquals(PACK_ID, OrderFile.encode(id));
        assertEquals(new UUID(0L, 7L), OrderFile.decode(OrderFile.encode(new UUID(0L, 7L))));
    }

    @Test
    void notAnIdIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> OrderFile.decode("not an id"));
        assertThrows(IllegalArgumentException.class, () -> OrderFile.decode("AAAA"));
    }

    @Test
    void parseReadsBetterQuestingsOrderLayout() {
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        List<String> lines = Arrays.asList(
            "# a comment",
            "",
            OrderFile.encode(a) + ": Tier 1: Steam",
            "garbage: line",
            "  " + OrderFile.encode(b) + "  ");

        assertEquals(Arrays.asList(a, b), OrderFile.parse(lines));
    }

    @Test
    void formatWritesIdAndPlainName() {
        UUID a = UUID.randomUUID();
        List<String> lines = OrderFile.format(Arrays.asList(a), id -> "\u00a76Gold\u00a7r\nName");

        assertTrue(lines.get(0).startsWith("#"));
        assertEquals(OrderFile.encode(a) + ": Gold Name", lines.get(1));
    }

    @Test
    void writeThenRead(@TempDir Path folder) throws IOException {
        File file = folder.resolve("sub/mp_server.txt").toFile();
        List<UUID> order = Arrays.asList(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());

        assertNull(OrderFile.read(file));
        OrderFile.write(file, order, id -> null);
        assertEquals(order, OrderFile.read(file));
    }
}
