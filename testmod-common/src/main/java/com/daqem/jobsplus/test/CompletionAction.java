package com.daqem.jobsplus.test;

import com.daqem.arc.api.action.AbstractAction;
import com.daqem.arc.api.action.IActionSerializer;
import com.daqem.arc.api.action.IActionType;
import com.daqem.arc.api.action.holder.IActionHolderType;
import com.daqem.arc.api.condition.ICondition;
import com.daqem.arc.api.reward.IReward;
import com.google.gson.JsonObject;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;

import java.util.List;

/** Simulates an external mod registering its own trigger without loading Questlines. */
final class CompletionAction extends AbstractAction {
    static final IActionType<CompletionAction> TYPE = IActionType.register(
            TestMod.getId("on_quest_complete"), new Serializer());

    private CompletionAction(Identifier id, Identifier holder, IActionHolderType<?> type,
                             List<IReward> rewards, List<ICondition> conditions) {
        super(id, holder, type, rewards, conditions);
    }

    @Override
    public IActionType<?> getType() {
        return TYPE;
    }

    private static class Serializer implements IActionSerializer<CompletionAction> {
        @Override
        public CompletionAction fromJson(Identifier id, JsonObject json, Identifier holder,
                                         IActionHolderType<?> type, List<IReward> rewards, List<ICondition> conditions) {
            return new CompletionAction(id, holder, type, rewards, conditions);
        }

        @Override
        public CompletionAction fromNetwork(Identifier id, RegistryFriendlyByteBuf buf, Identifier holder,
                                            IActionHolderType<?> type, List<IReward> rewards, List<ICondition> conditions) {
            return new CompletionAction(id, holder, type, rewards, conditions);
        }
    }
}
