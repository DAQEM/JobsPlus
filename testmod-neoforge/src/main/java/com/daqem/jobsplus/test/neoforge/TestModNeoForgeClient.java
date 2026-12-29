package com.daqem.jobsplus.test.neoforge;

import com.daqem.jobsplus.test.TestMod;
import com.daqem.jobsplus.test.TestModClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = TestMod.MOD_ID, dist = Dist.CLIENT)
public class TestModNeoForgeClient {
    public TestModNeoForgeClient() {
        TestModClient.init();
    }
}
