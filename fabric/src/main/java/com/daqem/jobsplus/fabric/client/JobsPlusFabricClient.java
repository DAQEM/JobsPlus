package com.daqem.jobsplus.fabric.client;

import com.daqem.jobsplus.client.JobsPlusClient;
import net.fabricmc.api.ClientModInitializer;

public class JobsPlusFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        JobsPlusClient.init();
    }
}
