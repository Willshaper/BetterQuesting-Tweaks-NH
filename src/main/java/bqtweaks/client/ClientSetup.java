package bqtweaks.client;

import java.io.File;

import net.minecraftforge.client.ClientCommandHandler;

import cpw.mods.fml.common.FMLCommonHandler;

/** Client-only start-up, kept apart so a server never loads these classes. */
public final class ClientSetup {

    private ClientSetup() {}

    public static void preInit(File configDirectory) {
        OrderStore.init(configDirectory);
        HiddenChapters.init(configDirectory);
        ClientTasks.register();
        FMLCommonHandler.instance()
            .bus()
            .register(new ConfigChangeHandler());
        ClientCommandHandler.instance.registerCommand(new CommandChapterOrder());
    }
}
