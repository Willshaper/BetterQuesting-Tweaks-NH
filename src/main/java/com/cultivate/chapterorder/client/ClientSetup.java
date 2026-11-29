package com.cultivate.chapterorder.client;

import java.io.File;

import net.minecraftforge.client.ClientCommandHandler;

/** Client-only start-up, kept apart so a server never loads these classes. */
public final class ClientSetup {

    private ClientSetup() {}

    public static void preInit(File configDirectory) {
        OrderStore.init(configDirectory);
        ClientTasks.register();
        ClientCommandHandler.instance.registerCommand(new CommandChapterOrder());
    }
}
