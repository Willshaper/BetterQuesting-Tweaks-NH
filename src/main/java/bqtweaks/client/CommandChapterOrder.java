package bqtweaks.client;

import java.util.Collections;
import java.util.List;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentTranslation;

/**
 * {@code /chapterorder reset} and {@code /chapterorder unhide}: client commands, so they work on any server.
 */
public class CommandChapterOrder extends CommandBase {

    private static final String RESET = "reset";
    private static final String UNHIDE = "unhide";

    @Override
    public String getCommandName() {
        return "chapterorder";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "bqtweaks.chapterorder.command.usage";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        return true;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if ((args.length == 1) && RESET.equalsIgnoreCase(args[0])) {
            sender.addChatMessage(
                new ChatComponentTranslation(
                    OrderStore.reset() ? "bqtweaks.chapterorder.command.reset"
                        : "bqtweaks.chapterorder.command.reset.none"));
        } else if ((args.length == 1) && UNHIDE.equalsIgnoreCase(args[0])) {
            sender.addChatMessage(
                new ChatComponentTranslation(
                    HiddenChapters.showAll() ? "bqtweaks.chapterorder.command.unhide"
                        : "bqtweaks.chapterorder.command.unhide.none"));
        } else {
            sender.addChatMessage(new ChatComponentTranslation("bqtweaks.chapterorder.command.help"));
        }
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender sender, String[] args) {
        return (args.length == 1) ? getListOfStringsMatchingLastWord(args, RESET, UNHIDE) : Collections.emptyList();
    }
}
