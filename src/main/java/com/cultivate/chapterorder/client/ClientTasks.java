package com.cultivate.chapterorder.client;

import java.util.ArrayList;
import java.util.List;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Work to do at the start of the next client tick, before that tick hands the open screen its mouse and key events.
 * Minecraft's own {@code func_152343_a} runs the task at once when called from the main thread, so it can't defer.
 */
public final class ClientTasks {

    private static final List<Runnable> PENDING = new ArrayList<>();

    private ClientTasks() {}

    static void register() {
        FMLCommonHandler.instance()
            .bus()
            .register(new ClientTasks());
    }

    /** Must be called on the main thread. */
    public static void nextTick(Runnable task) {
        PENDING.add(task);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if ((event.phase != TickEvent.Phase.START) || PENDING.isEmpty()) {
            return;
        }

        List<Runnable> tasks = new ArrayList<>(PENDING);

        PENDING.clear();
        tasks.forEach(Runnable::run);
    }
}
