package com.daqem.jobsplus.integration.arc.reward.rewards.job;

import com.daqem.arc.api.action.holder.IActionHolder;
import com.daqem.arc.api.action.result.ActionResult;
import com.daqem.arc.api.definition.ArcField;
import com.daqem.arc.api.definition.ArcFields;
import com.daqem.arc.api.player.ArcPlayer;
import com.daqem.arc.api.reward.AbstractReward;
import com.daqem.arc.api.reward.IRewardSerializer;
import com.daqem.arc.api.reward.IRewardType;
import com.daqem.arc.data.ActionData;
import com.daqem.jobsplus.integration.arc.data.type.JobsPlusActionDataType;
import com.daqem.jobsplus.integration.arc.holder.holders.job.JobInstance;
import com.daqem.jobsplus.integration.arc.holder.holders.powerup.PowerupInstance;
import com.daqem.jobsplus.integration.arc.reward.type.JobsPlusRewardType;
import com.daqem.jobsplus.player.JobsServerPlayer;
import com.daqem.jobsplus.player.job.Job;
import com.google.gson.JsonObject;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;

public class JobExpMultiplierReward extends AbstractReward {

    private final Identifier jobLocation;
    private final double multiplier;

    public JobExpMultiplierReward(double chance, int priority, Identifier jobLocation, double multiplier) {
        super(chance, priority);
        this.jobLocation = jobLocation;
        this.multiplier = multiplier;
    }

    @Override
    public IRewardType<?> getType() {
        return JobsPlusRewardType.JOB_EXP_MULTIPLIER;
    }

    @Override
    public ActionResult apply(ActionData actionData) {
        IActionHolder sourceActionHolder = actionData.getSourceActionHolder();
        ArcPlayer player = actionData.getPlayer();
        if (player instanceof JobsServerPlayer jobsServerPlayer) {
            Job job = actionData.getData(JobsPlusActionDataType.ONLY_FOR_JOB);
            if (job == null) {
                if (sourceActionHolder instanceof JobInstance jobInstance) {
                    if (!jobInstance.getIdentifier().equals(jobLocation)) return new ActionResult();
                    job = jobsServerPlayer.jobsplus$getJob(jobInstance);
                } else if (sourceActionHolder instanceof PowerupInstance powerupInstance) {
                    if (!powerupInstance.getJobLocation().equals(jobLocation)) return new ActionResult();
                    job = jobsServerPlayer.jobsplus$getJob(JobInstance.of(powerupInstance.getJobLocation()));
                }
            } else {
                if (!job.getJobInstance().getIdentifier().equals(jobLocation)) return new ActionResult();
            }
            if (job != null) {
                Double exp = actionData.getData(JobsPlusActionDataType.JOB_EXP);
                if (exp != null) {
                    double experience = (exp * this.multiplier) - exp;
                    job.addExperienceWithoutEvent(experience);
                }
            }
        }
        return new ActionResult();
    }

    @Override
    public Component getDescription() {
        return this.getDescription(JobInstance.nameOf(this.jobLocation), this.multiplier);
    }

    public Identifier getJobLocation() {
        return jobLocation;
    }

    public double getMultiplier() {
        return multiplier;
    }

    public static class Serializer implements IRewardSerializer<JobExpMultiplierReward> {

        @Override
        public void define(ArcFields<JobExpMultiplierReward> fields) {
            fields.field("job", ArcField.Type.IDENTIFIER, JobExpMultiplierReward::getJobLocation)
                    .keys("jobsplus.arc.field.job", "jobsplus.arc.field.job.description");
            fields.field("multiplier", ArcField.Type.NUMBER, JobExpMultiplierReward::getMultiplier);
        }

        @Override
        public JobExpMultiplierReward fromJson(JsonObject jsonObject, double chance, int priority) {
            return new JobExpMultiplierReward(
                    chance,
                    priority,
                    getIdentifier(jsonObject, "job"),
                    GsonHelper.getAsDouble(jsonObject, "multiplier"));
        }

        @Override
        public JobExpMultiplierReward fromNetwork(RegistryFriendlyByteBuf friendlyByteBuf, double chance, int priority) {
            return new JobExpMultiplierReward(
                    chance,
                    priority,
                    friendlyByteBuf.readIdentifier(),
                    friendlyByteBuf.readDouble());
        }

        @Override
        public void toNetwork(RegistryFriendlyByteBuf friendlyByteBuf, JobExpMultiplierReward type) {
            IRewardSerializer.super.toNetwork(friendlyByteBuf, type);
            friendlyByteBuf.writeIdentifier(type.jobLocation);
            friendlyByteBuf.writeDouble(type.multiplier);
        }
    }
}
