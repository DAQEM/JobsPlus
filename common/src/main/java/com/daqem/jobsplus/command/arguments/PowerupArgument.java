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
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class PowerupArgument implements SerializableArgument.ContextFree<PowerupInstance> {

    public static final PowerupArgument INSTANCE = new PowerupArgument();
    public static final SerializableArgument.Type<PowerupArgument> TYPE = SerializableArgument.singletonType(INSTANCE);

    public static ArgumentType<PowerupInstance> powerup() {
        return INSTANCE.toBrigadier();
    }

    @Override
    public PowerupInstance parse(StringReader reader) throws CommandSyntaxException {
        return PowerupManager.getInstance().getAllPowerups().get(Identifier.read(reader));
    }

    @Override
    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        List<Identifier> powerups = new ArrayList<>();
        try {
            powerups = context.getArgument("job", JobInstance.class).getPowerups().stream().map(PowerupInstance::getIdentifier).toList();
        } catch (NullPointerException ignored) {
        }
        return SuggestionContext.suggestResource(powerups, builder);
    }

    @Override
    public SerializableArgument.Type<PowerupArgument> type() {
        return TYPE;
    }

    public static PowerupInstance getPowerup(CommandContext<?> context, String name) {
        return context.getArgument(name, PowerupInstance.class);
    }
}
