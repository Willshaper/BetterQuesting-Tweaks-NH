package bqtweaks.client;

import java.util.UUID;

import net.minecraft.entity.player.EntityPlayer;

import betterquesting.api.api.ApiReference;
import betterquesting.api.api.QuestingAPI;
import betterquesting.api.enums.EnumQuestVisibility;
import betterquesting.api.properties.NativeProps;
import betterquesting.api.questing.IQuest;
import betterquesting.questing.QuestDatabase;

/**
 * BetterQuesting's rule for whether a quest is shown ({@code QuestCache.isQuestShown}), without its View Mode step: the
 * quests a player sees with View Mode off.
 *
 * <p>
 * Copied rather than calling BetterQuesting's own with View Mode switched off for a moment: in single player its
 * server side reads the same View Mode setting when it refreshes its quest cache, and could catch it switched off.
 * </p>
 */
public final class QuestVisibility {

    private QuestVisibility() {}

    public static boolean shownWithoutViewMode(IQuest quest, UUID uuid, EntityPlayer player) {
        if (quest == null || uuid == null) {
            return false;
        }

        final EnumQuestVisibility visibility = quest.getProperty(NativeProps.VISIBILITY);

        // no visibility set falls through to "shown" in BetterQuesting's rule too
        if (visibility == null || visibility == EnumQuestVisibility.ALWAYS
            || QuestingAPI.getAPI(ApiReference.SETTINGS)
                .canUserEdit(player)) {
            return true;
        }

        switch (visibility) {
            case HIDDEN:
                return false;
            case SECRET:
            case UNLOCKED:
                return quest.isComplete(uuid) || quest.isUnlocked(uuid);
            case NORMAL:
                // done, unlocked, or the next one up: every quest it needs is unlocked
                return quest.isComplete(uuid) || quest.isUnlocked(uuid)
                    || QuestDatabase.INSTANCE.getAll(quest.getRequirements())
                        .allMatch(required -> required.isUnlocked(uuid));
            case COMPLETED:
                return quest.isComplete(uuid);
            case CHAIN:
                return quest.getRequirements()
                    .isEmpty()
                    || QuestDatabase.INSTANCE.getAll(quest.getRequirements())
                        .anyMatch(required -> shownWithoutViewMode(required, uuid, player));
            default:
                return true;
        }
    }
}
