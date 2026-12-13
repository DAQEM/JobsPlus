package com.daqem.jobsplus.neoforge;

import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.command.arguments.EnumArgument;
import com.daqem.jobsplus.command.arguments.JobArgument;
import com.daqem.jobsplus.command.arguments.PowerupArgument;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(JobsPlus.MOD_ID)
public class JobsPlusNeoForge {

    public JobsPlusNeoForge(IEventBus modEventBus) {
        JobsPlus.init();
        registerCommandArgumentTypes(modEventBus);
    }

    private void registerCommandArgumentTypes(IEventBus modEventBus) {
        DeferredRegister<SerializableArgument.Type<?>> argTypeRegistry = DeferredRegister.create(Registries.COMMAND_ARGUMENT_TYPE, JobsPlus.MOD_ID);
        argTypeRegistry.register("job", () -> JobArgument.TYPE);
        argTypeRegistry.register("powerup", () -> PowerupArgument.TYPE);
        argTypeRegistry.register("enum", () -> EnumArgument.TYPE);
        argTypeRegistry.register(modEventBus);
    }
}
