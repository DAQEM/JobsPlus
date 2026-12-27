package com.daqem.jobsplus.test.forge;

import com.daqem.knot.api.platform.Platform;
import com.daqem.jobsplus.test.TestMod;
import com.daqem.jobsplus.test.TestModClient;
import net.minecraftforge.fml.common.Mod;

@Mod(TestMod.MOD_ID)
public class TestModForge {

    public TestModForge() {
        TestMod.init();
        Platform.INFO.executeOnPhysicalClient(() -> TestModClient::init);
    }
}
