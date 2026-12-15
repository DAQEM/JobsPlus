package com.daqem.jobsplus.command.arguments;


import com.daqem.jobsplus.integration.arc.holder.holders.job.JobInstance;
import com.daqem.jobsplus.integration.arc.holder.holders.powerup.PowerupInstance;
import com.daqem.jobsplus.integration.arc.holder.holders.powerup.PowerupManager;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class PowerupArgument implements ArgumentType<PowerupInstance> {

    public static final PowerupArgument INSTANCE = new PowerupArgument();
    public static final SingletonArgumentInfo<PowerupArgument> TYPE = SingletonArgumentInfo.contextFree(() -> INSTANCE);

    public static ArgumentType<PowerupInstance> powerup() {
        return INSTANCE;
    }

    @Override
    public PowerupInstance parse(StringReader reader) throws CommandSyntaxException {
        return PowerupManager.getInstance().getAllPowerups().get(ResourceLocation.read(reader));
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        List<ResourceLocation> powerups = new ArrayList<>();
        try {
            powerups = context.getArgument("job", JobInstance.class).getPowerups().stream().map(PowerupInstance::getIdentifier).toList();
        } catch (NullPointerException ignored) {
        }
        return SharedSuggestionProvider.suggestResource(powerups, builder);
    }

    public static PowerupInstance getPowerup(CommandContext<?> context, String name) {
        return context.getArgument(name, PowerupInstance.class);
    }
}
