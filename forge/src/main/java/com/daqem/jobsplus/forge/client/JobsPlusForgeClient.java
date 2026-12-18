package com.daqem.jobsplus.forge.client;

import com.daqem.jobsplus.client.JobsPlusClient;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.IEventBus;

public final class JobsPlusForgeClient {

    private JobsPlusForgeClient() {
    }

    public static void init(IEventBus modEventBus) {
        JobsPlusClient.init();
        modEventBus.addListener(JobsPlusForgeClient::registerKeyBindings);
    }

    private static void registerKeyBindings(RegisterKeyMappingsEvent event) {
        event.register(JobsPlusClient.OPEN_MENU);
    }
}
