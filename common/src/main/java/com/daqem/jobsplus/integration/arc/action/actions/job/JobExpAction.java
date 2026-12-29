package com.daqem.jobsplus.integration.arc.action.actions.job;

import com.daqem.arc.api.action.AbstractAction;
import com.daqem.arc.api.action.IActionSerializer;
import com.daqem.arc.api.action.IActionType;
import com.daqem.arc.api.action.holder.IActionHolderType;
import com.daqem.arc.api.condition.ICondition;
import com.daqem.arc.api.definition.ArcFields;
import com.daqem.arc.api.reward.IReward;
import com.daqem.jobsplus.integration.arc.action.type.JobsPlusActionType;
import com.google.gson.JsonObject;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;

import java.util.List;

public class JobExpAction extends AbstractAction {

    public JobExpAction(Identifier location, Identifier actionHolderLocation, IActionHolderType<?> actionHolderType, List<IReward> rewards, List<ICondition> conditions) {
        super(location, actionHolderLocation, actionHolderType, rewards, conditions);
    }

    @Override
    public IActionType<?> getType() {
        return JobsPlusActionType.JOB_EXP;
    }

    public static class Serializer implements IActionSerializer<JobExpAction> {

        /** No properties beyond Arc's standard action fields. */
        @Override
        public void define(ArcFields<JobExpAction> fields) {
        }

        @Override
        public JobExpAction fromJson(Identifier location, JsonObject jsonObject, Identifier actionHolderLocation, IActionHolderType<?> actionHolderType, List<IReward> rewards, List<ICondition> conditions) {
            return new JobExpAction(location, actionHolderLocation, actionHolderType, rewards, conditions);
        }

        @Override
        public JobExpAction fromNetwork(Identifier location, RegistryFriendlyByteBuf friendlyByteBuf, Identifier actionHolderLocation, IActionHolderType<?> actionHolderType, List<IReward> rewards, List<ICondition> conditions) {
            return new JobExpAction(location, actionHolderLocation, actionHolderType, rewards, conditions);
        }

        @Override
        public void toNetwork(RegistryFriendlyByteBuf friendlyByteBuf, JobExpAction type) {
            IActionSerializer.super.toNetwork(friendlyByteBuf, type);
        }
    }
}
