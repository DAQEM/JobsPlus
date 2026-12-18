package com.daqem.jobsplus.client.event;

import com.daqem.jobsplus.client.JobsPlusClient;
import com.daqem.jobsplus.client.gui.jobs.JobsScreen;
import com.daqem.jobsplus.networking.c2s.ServerboundOpenJobsScreenPacket;
import com.daqem.knot.Knot;
import com.daqem.knot.events.EventResult;
import net.minecraft.client.gui.screens.Screen;

public class EventKeyPressed {

    public static void registerEvent() {
        Knot.Events.Client.RAW_INPUT_KEY_PRESSED.register((client, keyCode, scanCode, action, modifiers) -> {
            Screen screen = client.screen;
            if (JobsPlusClient.OPEN_MENU.matches(keyCode, scanCode) && action == 1) {
                if (screen instanceof JobsScreen) screen.onClose();
                else if (screen == null) Knot.NETWORKING.sendToServer(new ServerboundOpenJobsScreenPacket());
            }
            return EventResult.PASS;
        });
    }
}
