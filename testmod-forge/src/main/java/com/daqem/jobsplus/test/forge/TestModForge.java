package com.daqem.jobsplus.test.forge;

import com.daqem.jobsplus.test.TestMod;
import com.daqem.jobsplus.test.TestModClient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(TestMod.MOD_ID)
public class TestModForge {

    public TestModForge() {
        TestMod.init();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            TestModClient.init();
        }
    }
}
