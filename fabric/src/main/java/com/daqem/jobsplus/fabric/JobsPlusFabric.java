package com.daqem.jobsplus.fabric;

import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.command.arguments.EnumArgument;
import com.daqem.jobsplus.command.arguments.JobArgument;
import com.daqem.jobsplus.command.arguments.PowerupArgument;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class JobsPlusFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        JobsPlus.init();

        registerCommandArgumentTypes();
    }

    private void registerCommandArgumentTypes() {
        Registry.register(BuiltInRegistries.COMMAND_ARGUMENT_TYPE, JobsPlus.API.getId("job"), JobArgument.TYPE);
        Registry.register(BuiltInRegistries.COMMAND_ARGUMENT_TYPE, JobsPlus.API.getId("powerup"), PowerupArgument.TYPE);
        Registry.register(BuiltInRegistries.COMMAND_ARGUMENT_TYPE, JobsPlus.API.getId("enum"), EnumArgument.TYPE);
    }
}
