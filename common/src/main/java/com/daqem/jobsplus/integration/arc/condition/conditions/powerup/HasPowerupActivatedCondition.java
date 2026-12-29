package com.daqem.jobsplus.integration.arc.condition.conditions.powerup;

import com.daqem.arc.api.condition.AbstractCondition;
import com.daqem.arc.api.condition.ICondition;
import com.daqem.arc.api.condition.IConditionSerializer;
import com.daqem.arc.api.condition.IConditionType;
import com.daqem.arc.api.definition.ArcField;
import com.daqem.arc.api.definition.ArcFields;
import com.daqem.arc.data.ActionData;
import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.integration.arc.condition.type.JobsPlusConditionType;
import com.daqem.jobsplus.integration.arc.holder.holders.powerup.PowerupInstance;
import com.daqem.jobsplus.player.JobsServerPlayer;
import com.daqem.jobsplus.player.job.powerup.Powerup;
import com.daqem.jobsplus.player.job.powerup.PowerupState;
import com.google.gson.JsonObject;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class HasPowerupActivatedCondition extends AbstractCondition  {

    private final Identifier powerupLocation;

    public HasPowerupActivatedCondition(boolean inverted, Identifier powerupLocation) {
        super(inverted);
        this.powerupLocation = powerupLocation;
    }

    @Override
    public IConditionType<? extends ICondition> getType() {
        return JobsPlusConditionType.HAS_POWERUP_ACTIVATED;
    }

    @Override
    public boolean isMet(ActionData actionData) {
        PowerupInstance powerupInstance = PowerupInstance.of(powerupLocation);
        if (powerupInstance != null) {
            if (powerupInstance.getIdentifier().equals(powerupLocation)) {
                if (actionData.getPlayer() instanceof JobsServerPlayer jobsServerPlayer) {
                    Powerup powerup = jobsServerPlayer.jobsplus$getPowerup(powerupInstance);
                    return powerup != null && powerup.getState() == PowerupState.ACTIVE;
                }
            }
        } else if (!actionData.isPreview()) {
            JobsPlus.API.LOGGER.error("Powerup {} does not exist! Trying to use it in the condition has_powerup_activated.", powerupLocation);
        }
        return false;
    }

    @Override
    public ItemStack getIcon() {
        PowerupInstance powerupInstance = PowerupInstance.of(powerupLocation);
        return powerupInstance == null ? ItemStack.EMPTY : powerupInstance.getIconTemplate().create();
    }

    @Override
    public Component getDescription() {
        return getDescription(PowerupInstance.nameOf(powerupLocation));
    }

    public Identifier getPowerupLocation() {
        return powerupLocation;
    }

    public static class Serializer implements IConditionSerializer<HasPowerupActivatedCondition> {

        @Override
        public void define(ArcFields<HasPowerupActivatedCondition> fields) {
            fields.field("powerup", ArcField.Type.IDENTIFIER, HasPowerupActivatedCondition::getPowerupLocation)
                    .keys("jobsplus.arc.field.powerup", "jobsplus.arc.field.powerup.description");
        }

        @Override
        public HasPowerupActivatedCondition fromJson(Identifier location, JsonObject jsonObject, boolean inverted) {
            return new HasPowerupActivatedCondition(
                    inverted,
                    getIdentifier(jsonObject, "powerup"));
        }

        @Override
        public HasPowerupActivatedCondition fromNetwork(Identifier location, RegistryFriendlyByteBuf friendlyByteBuf, boolean inverted) {
            return new HasPowerupActivatedCondition(
                    inverted,
                    friendlyByteBuf.readIdentifier());
        }

        @Override
        public void toNetwork(RegistryFriendlyByteBuf friendlyByteBuf, HasPowerupActivatedCondition type) {
            IConditionSerializer.super.toNetwork(friendlyByteBuf, type);
            friendlyByteBuf.writeIdentifier(type.powerupLocation);
        }
    }
}
