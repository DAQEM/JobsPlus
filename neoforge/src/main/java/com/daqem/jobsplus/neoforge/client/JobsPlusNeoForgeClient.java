package com.daqem.jobsplus.neoforge.client;

import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.client.JobsPlusClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = JobsPlus.MOD_ID, dist = Dist.CLIENT)
public class JobsPlusNeoForgeClient {

    public JobsPlusNeoForgeClient() {
        JobsPlusClient.init();
    }
}
