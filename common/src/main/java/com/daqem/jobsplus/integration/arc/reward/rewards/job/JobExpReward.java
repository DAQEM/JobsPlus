package com.daqem.jobsplus.integration.arc.reward.rewards.job;

import com.daqem.arc.api.action.result.ActionResult;
import com.daqem.arc.api.definition.ArcField;
import com.daqem.arc.api.definition.ArcFields;
import com.daqem.arc.api.math.INumberProvider;
import com.daqem.arc.api.math.INumberProviderSerializer;
import com.daqem.arc.api.reward.AbstractReward;
import com.daqem.arc.api.reward.IRewardSerializer;
import com.daqem.arc.api.reward.IRewardType;
import com.daqem.arc.data.ActionData;
import com.daqem.arc.data.math.ConstantNumberProvider;
import com.daqem.jobsplus.integration.arc.holder.holders.job.JobInstance;
import com.daqem.jobsplus.integration.arc.reward.type.JobsPlusRewardType;
import com.daqem.jobsplus.player.JobsServerPlayer;
import com.daqem.jobsplus.player.job.Job;
import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public class JobExpReward extends AbstractReward {

    private final INumberProvider min;
    private final INumberProvider max;
    private final @Nullable Identifier jobLocation;

    public JobExpReward(double chance, int priority, INumberProvider min, INumberProvider max) {
        this(chance, priority, min, max, null);
    }

    /** An explicit job overrides the source holder. A null target requires a job holder. */
    public JobExpReward(double chance, int priority, INumberProvider min, INumberProvider max, @Nullable Identifier jobLocation) {
        super(chance, priority);
        this.min = min;
        this.max = max;
        this.jobLocation = jobLocation;
    }

    /** Returns the configured target, or null for a holder-relative reward. */
    public @Nullable Identifier getJobLocation() {
        return jobLocation;
    }

    @Override
    public Component getDescription() {
        Component range = this.getDescription(min.getDescription(), max.getDescription());
        if (jobLocation == null) return range;
        return Component.translatable("jobsplus.reward.job_exp.target", JobInstance.nameOf(jobLocation), range);
    }

    public INumberProvider getMin() {
        return min;
    }

    public INumberProvider getMax() {
        return max;
    }

    @Override
    public IRewardType<?> getType() {
        return JobsPlusRewardType.JOB_EXP;
    }

    @Override
    public ActionResult apply(ActionData actionData) {
        if (!(actionData.getPlayer() instanceof JobsServerPlayer player)) return new ActionResult();

        JobInstance target = jobLocation != null ? JobInstance.of(jobLocation)
                : actionData.getSourceActionHolder() instanceof JobInstance source ? source : null;
        if (target == null) return new ActionResult();
        Job job = player.jobsplus$getJob(target);
        if (job == null || job.getLevel() <= 0) return new ActionResult();

        double a = min.resolve(actionData);
        double b = max.resolve(actionData);
        double roll = actionData.getPlayer().arc$getPlayer().getRandom().nextDouble();
        job.addExperience(Math.min(a, b) + Math.abs(a - b) * roll);
        return new ActionResult();
    }

    public static class Serializer implements IRewardSerializer<JobExpReward> {

        @Override
        public void define(ArcFields<JobExpReward> fields) {
            fields.field("min", ArcField.Type.NUMBER_PROVIDER, JobExpReward::getMin).optional(0);
            fields.field("max", ArcField.Type.NUMBER_PROVIDER, JobExpReward::getMax).optional(0);
            fields.field("job", ArcField.Type.IDENTIFIER, JobExpReward::getJobLocation)
                    .derived("source job holder")
                    .keys("jobsplus.arc.field.job", "jobsplus.arc.field.job.description");
        }

        @Override
        public JobExpReward fromJson(JsonObject jsonObject, double chance, int priority) {
            return new JobExpReward(
                    chance,
                    priority,
                    getNumberProvider(jsonObject, "min", new ConstantNumberProvider(0.0)),
                    getNumberProvider(jsonObject, "max", new ConstantNumberProvider(0.0)),
                    getOptionalIdentifier(jsonObject, "job")
            );
        }

        @Override
        public JobExpReward fromNetwork(RegistryFriendlyByteBuf buf, double chance, int priority) {
            return new JobExpReward(
                    chance,
                    priority,
                    INumberProviderSerializer.fromNetworkStatic(buf),
                    INumberProviderSerializer.fromNetworkStatic(buf),
                    buf.readNullable(FriendlyByteBuf::readIdentifier)
            );
        }

        @Override
        public void toNetwork(RegistryFriendlyByteBuf buf, JobExpReward type) {
            IRewardSerializer.super.toNetwork(buf, type);
            INumberProviderSerializer.toNetwork(type.min, buf);
            INumberProviderSerializer.toNetwork(type.max, buf);
            buf.writeNullable(type.jobLocation, FriendlyByteBuf::writeIdentifier);
        }
    }
}
