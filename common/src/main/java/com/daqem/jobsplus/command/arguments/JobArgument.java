package com.daqem.jobsplus.command.arguments;

import com.daqem.jobsplus.integration.arc.holder.holders.job.JobInstance;
import com.daqem.jobsplus.integration.arc.holder.holders.job.JobManager;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.resources.Identifier;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

public class JobArgument implements SerializableArgument.ContextFree<JobInstance> {

    public static final JobArgument INSTANCE = new JobArgument();
    public static final SerializableArgument.Type<JobArgument> TYPE = SerializableArgument.singletonType(INSTANCE);

    public static ArgumentType<JobInstance> job() {
        return INSTANCE.toBrigadier();
    }

    @Override
    public JobInstance parse(StringReader reader) throws CommandSyntaxException {
        return JobManager.getInstance().getJobs().get(Identifier.read(reader));
    }

    @Override
    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        Collection<Identifier> jobs = JobManager.getInstance().getJobs().keySet();
        return SuggestionContext.suggestResource(jobs, builder);
    }

    @Override
    public SerializableArgument.Type<JobArgument> type() {
        return TYPE;
    }

    public static JobInstance getJob(CommandContext<?> context, String name) {
        return context.getArgument(name, JobInstance.class);
    }
}