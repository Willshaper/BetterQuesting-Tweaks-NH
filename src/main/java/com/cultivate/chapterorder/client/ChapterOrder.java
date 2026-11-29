package com.cultivate.chapterorder.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.cultivate.chapterorder.order.Orders;

import betterquesting.api.questing.IQuestLine;
import betterquesting.api2.utils.QuestTranslation;
import betterquesting.questing.QuestLineDatabase;

/**
 * Applies the player's own chapter order on top of the one BetterQuesting got from the server. BetterQuesting's data
 * is never changed: the order is only swapped where the quest book's chapter list reads it.
 */
public final class ChapterOrder {

    private ChapterOrder() {}

    /**
     * @param entries BetterQuesting's chapters, in the server's order
     * @return the same chapters in the player's order, or {@code entries} itself when there is no saved order
     */
    public static List<Map.Entry<UUID, IQuestLine>> apply(List<Map.Entry<UUID, IQuestLine>> entries) {
        List<UUID> saved = OrderStore.current();

        if (saved == null) {
            return entries;
        }

        Map<UUID, Map.Entry<UUID, IQuestLine>> byId = new HashMap<>();
        List<UUID> server = new ArrayList<>(entries.size());

        for (Map.Entry<UUID, IQuestLine> entry : entries) {
            byId.put(entry.getKey(), entry);
            server.add(entry.getKey());
        }

        List<Map.Entry<UUID, IQuestLine>> ordered = new ArrayList<>(entries.size());

        for (UUID id : Orders.merge(server, saved)) {
            ordered.add(byId.get(id));
        }
        return ordered;
    }

    /** @return every chapter, in the order the player sees them (hidden ones included) */
    public static List<UUID> current() {
        List<UUID> server = new ArrayList<>();

        for (Map.Entry<UUID, IQuestLine> entry : QuestLineDatabase.INSTANCE.getOrderedEntries()) {
            server.add(entry.getKey());
        }

        List<UUID> saved = OrderStore.current();
        return (saved == null) ? server : Orders.merge(server, saved);
    }

    public static void save(List<UUID> order) {
        OrderStore.save(order, id -> {
            IQuestLine chapter = QuestLineDatabase.INSTANCE.get(id);
            return (chapter == null) ? null : QuestTranslation.translateQuestLineName(id, chapter);
        });
    }
}
