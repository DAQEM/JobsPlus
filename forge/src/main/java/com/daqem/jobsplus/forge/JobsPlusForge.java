package com.daqem.jobsplus.forge;

import com.daqem.knot.api.platform.Platform;
import com.daqem.jobsplus.client.JobsPlusClient;
import com.daqem.jobsplus.JobsPlus;
import net.minecraftforge.fml.common.Mod;

@Mod(JobsPlus.MOD_ID)
public class JobsPlusForge {

    public JobsPlusForge() {
        JobsPlus.init();
        Platform.INFO.executeOnPhysicalClient(() -> JobsPlusClient::init);
    }
}
