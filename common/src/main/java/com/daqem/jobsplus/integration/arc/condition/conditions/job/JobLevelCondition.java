package com.daqem.jobsplus.integration.arc.condition.conditions.job;

import com.daqem.arc.api.condition.AbstractCondition;
import com.daqem.arc.api.condition.ICondition;
import com.daqem.arc.api.condition.IConditionSerializer;
import com.daqem.arc.api.condition.IConditionType;
import com.daqem.arc.api.definition.ArcField;
import com.daqem.arc.api.definition.ArcFields;
import com.daqem.arc.api.math.INumberProvider;
import com.daqem.arc.api.math.INumberProviderSerializer;
import com.daqem.arc.data.ActionData;
import com.daqem.arc.data.math.ConstantNumberProvider;
import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.integration.arc.condition.type.JobsPlusConditionType;
import com.daqem.jobsplus.integration.arc.holder.holders.job.JobInstance;
import com.daqem.jobsplus.player.JobsPlayer;
import com.daqem.jobsplus.player.job.Job;
import com.google.gson.JsonObject;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;

public class JobLevelCondition extends AbstractCondition implements IJobCondition {

    private static final String EMPTY_JOB_LOCATION = "jobsplus:empty";

    private final Identifier jobLocation;
    private final INumberProvider level;

    public JobLevelCondition(boolean inverted, Identifier jobLocation, INumberProvider level) {
        super(inverted);
        this.jobLocation = jobLocation;
        this.level = level;
    }

    @Override
    public boolean isMet(ActionData actionData) {
        JobInstance jobInstance;
        if (!jobLocation.equals(Identifier.parse(EMPTY_JOB_LOCATION))) {
            jobInstance = JobInstance.of(jobLocation);
        } else if (actionData.getSourceActionHolder() instanceof JobInstance jobInstance2) {
            jobInstance = jobInstance2;
        } else {
            return false;
        }

        int playerJobLevel = 0;
        if (actionData.getPlayer() instanceof JobsPlayer player) {
            Job playerJob = player.jobsplus$getJob(jobInstance);
            if (playerJob != null) {
                playerJobLevel = playerJob.getLevel();
            }
        }

        return playerJobLevel >= this.level.resolve(actionData);
    }

    @Override
    public int getRequiredLevel() {
        return level instanceof ConstantNumberProvider cnp ? (int) cnp.resolve(null) : 0;
    }

    @Override
    public IConditionType<? extends ICondition> getType() {
        return JobsPlusConditionType.JOB_LEVEL;
    }

    @Override
    public Identifier getJobLocation() {
        return jobLocation;
    }

    @Override
    public ItemStack getIcon() {
        JobInstance jobInstance = isHolderRelative() ? null : JobInstance.of(jobLocation);
        return jobInstance == null ? ItemStack.EMPTY : jobInstance.getIconTemplate().create();
    }

    @Override
    public Component getDescription() {
        Component job = isHolderRelative() ? JobsPlus.API.translatable("arc.source_job") : JobInstance.nameOf(jobLocation);
        return this.getDescription(job, this.level.getDescription());
    }

    /** True when the condition reads the job from the source holder instead of a configured ID. */
    public boolean isHolderRelative() {
        return jobLocation.toString().equals(EMPTY_JOB_LOCATION);
    }

    public static class Serializer implements IConditionSerializer<JobLevelCondition> {

        @Override
        public void define(ArcFields<JobLevelCondition> fields) {
            fields.field("job", ArcField.Type.IDENTIFIER, c -> c.isHolderRelative() ? null : c.getJobLocation())
                    .derived("source job holder")
                    .keys("jobsplus.arc.field.job", "jobsplus.arc.field.job.description");
            fields.field("level", ArcField.Type.NUMBER_PROVIDER, c -> c.level).optional(0)
                    .keys("jobsplus.arc.field.job_level", "jobsplus.arc.field.job_level.description");
        }

        @Override
        public JobLevelCondition fromJson(Identifier location, JsonObject jsonObject, boolean inverted) {
            return new JobLevelCondition(
                    inverted,
                    Identifier.parse(GsonHelper.getAsString(jsonObject, "job", EMPTY_JOB_LOCATION)),
                    getNumberProvider(jsonObject, "level", new ConstantNumberProvider(0.0))
            );
        }

        @Override
        public JobLevelCondition fromNetwork(Identifier location, RegistryFriendlyByteBuf buf, boolean inverted) {
            return new JobLevelCondition(inverted, buf.readIdentifier(), INumberProviderSerializer.fromNetworkStatic(buf));
        }

        @Override
        public void toNetwork(RegistryFriendlyByteBuf buf, JobLevelCondition type) {
            IConditionSerializer.super.toNetwork(buf, type);
            buf.writeIdentifier(type.jobLocation);
            INumberProviderSerializer.toNetwork(type.level, buf);
        }
    }
}