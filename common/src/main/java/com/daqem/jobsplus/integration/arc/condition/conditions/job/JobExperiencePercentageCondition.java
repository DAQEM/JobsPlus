package com.daqem.jobsplus.integration.arc.condition.conditions.job;

import com.daqem.arc.api.condition.AbstractCondition;
import com.daqem.arc.api.condition.ICondition;
import com.daqem.arc.api.condition.IConditionSerializer;
import com.daqem.arc.api.condition.IConditionType;
import com.daqem.arc.api.definition.ArcField;
import com.daqem.arc.api.definition.ArcFields;
import com.daqem.arc.data.ActionData;
import com.daqem.jobsplus.integration.arc.condition.type.JobsPlusConditionType;
import com.daqem.jobsplus.integration.arc.holder.holders.job.JobInstance;
import com.daqem.jobsplus.player.JobsPlayer;
import com.daqem.jobsplus.player.JobsServerPlayer;
import com.daqem.jobsplus.player.job.Job;
import com.google.gson.JsonObject;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;

public class JobExperiencePercentageCondition extends AbstractCondition {

    private final double percentage;

    public JobExperiencePercentageCondition(boolean inverted, double percentage) {
        super(inverted);
        this.percentage = percentage;
    }

    @Override
    public boolean isMet(ActionData actionData) {
        if (actionData.getSourceActionHolder() instanceof JobInstance jobInstance) {
            if (actionData.getPlayer() instanceof JobsPlayer player) {
                Job job = player.jobsplus$getJob(jobInstance);
                if (job != null) {
                    return job.getExperiencePercentage() >= percentage;
                }
            }
        }
        return false;
    }

    @Override
    public IConditionType<? extends ICondition> getType() {
        return JobsPlusConditionType.JOB_EXPERIENCE_PERCENTAGE;
    }

    @Override
    public Component getDescription() {
        return getDescription(this.percentage);
    }

    public double getPercentage() {
        return percentage;
    }

    public static class Serializer implements IConditionSerializer<JobExperiencePercentageCondition> {

        @Override
        public void define(ArcFields<JobExperiencePercentageCondition> fields) {
            fields.field("percentage", ArcField.Type.NUMBER, JobExperiencePercentageCondition::getPercentage)
                    .range(0, 100)
                    .keys("jobsplus.arc.field.percentage", "jobsplus.arc.field.percentage.description");
        }

        @Override
        public JobExperiencePercentageCondition fromJson(Identifier location, JsonObject jsonObject, boolean inverted) {
            return new JobExperiencePercentageCondition(
                    inverted,
                    GsonHelper.getAsDouble(jsonObject, "percentage"));
        }

        @Override
        public JobExperiencePercentageCondition fromNetwork(Identifier location, RegistryFriendlyByteBuf friendlyByteBuf, boolean inverted) {
            return new JobExperiencePercentageCondition(
                    inverted,
                    friendlyByteBuf.readDouble());
        }

        @Override
        public void toNetwork(RegistryFriendlyByteBuf friendlyByteBuf, JobExperiencePercentageCondition type) {
            IConditionSerializer.super.toNetwork(friendlyByteBuf, type);
            friendlyByteBuf.writeDouble(type.percentage);
        }
    }
}
