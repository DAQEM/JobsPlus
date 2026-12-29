package com.daqem.jobsplus.integration.arc.condition.conditions.job.powerup;

import com.daqem.arc.api.condition.AbstractCondition;
import com.daqem.arc.api.condition.ICondition;
import com.daqem.arc.api.condition.IConditionSerializer;
import com.daqem.arc.api.condition.IConditionType;
import com.daqem.arc.api.definition.ArcField;
import com.daqem.arc.api.definition.ArcFields;
import com.daqem.arc.data.ActionData;
import com.daqem.jobsplus.integration.arc.condition.type.JobsPlusConditionType;
import com.daqem.jobsplus.integration.arc.holder.holders.powerup.PowerupInstance;
import com.daqem.jobsplus.player.JobsPlayer;
import com.daqem.jobsplus.player.job.powerup.Powerup;
import com.daqem.jobsplus.player.job.powerup.PowerupState;
import com.google.gson.JsonObject;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public class PowerupNotActiveCondition extends AbstractCondition {

    private final Identifier powerupThatShouldNotBeActiveLocation;

    public PowerupNotActiveCondition(boolean inverted, Identifier powerupThatShouldNotBeActiveLocation) {
        super(inverted);
        this.powerupThatShouldNotBeActiveLocation = powerupThatShouldNotBeActiveLocation;
    }

    @Override
    public boolean isMet(ActionData actionData) {
        if (actionData.getPlayer() instanceof JobsPlayer player) {
            PowerupInstance powerupInstance = PowerupInstance.of(powerupThatShouldNotBeActiveLocation);
            if (powerupInstance == null) {
                return false;
            }
            Optional<Powerup> powerup = player.jobsplus$getJobs().stream()
                    .map(job -> job.getPowerupManager().getPowerup(powerupInstance))
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .findFirst();

            return powerup.isEmpty() ||
                    (powerup.get().getPowerupInstance().getIdentifier().equals(this.powerupThatShouldNotBeActiveLocation)
                            && powerup.get().getState() != PowerupState.ACTIVE);
        }
        return false;
    }

    @Override
    public IConditionType<? extends ICondition> getType() {
        return JobsPlusConditionType.POWERUP_NOT_ACTIVE;
    }

    @Override
    public ItemStack getIcon() {
        PowerupInstance powerupInstance = PowerupInstance.of(powerupThatShouldNotBeActiveLocation);
        return powerupInstance == null ? ItemStack.EMPTY : powerupInstance.getIconTemplate().create();
    }

    @Override
    public Component getDescription() {
        return getDescription(PowerupInstance.nameOf(powerupThatShouldNotBeActiveLocation));
    }

    public Identifier getPowerupLocation() {
        return powerupThatShouldNotBeActiveLocation;
    }

    public static class Serializer implements IConditionSerializer<PowerupNotActiveCondition> {

        @Override
        public void define(ArcFields<PowerupNotActiveCondition> fields) {
            fields.field("powerup", ArcField.Type.IDENTIFIER, PowerupNotActiveCondition::getPowerupLocation)
                    .keys("jobsplus.arc.field.powerup", "jobsplus.arc.field.powerup.description");
        }


        @Override
        public PowerupNotActiveCondition fromJson(Identifier location, JsonObject jsonObject, boolean inverted) {
            return new PowerupNotActiveCondition(
                    inverted,
                    getIdentifier(jsonObject, "powerup"));
        }

        @Override
        public PowerupNotActiveCondition fromNetwork(Identifier location, RegistryFriendlyByteBuf friendlyByteBuf, boolean inverted) {
            return new PowerupNotActiveCondition(
                    inverted,
                    friendlyByteBuf.readIdentifier());
        }

        @Override
        public void toNetwork(RegistryFriendlyByteBuf friendlyByteBuf, PowerupNotActiveCondition type) {
            IConditionSerializer.super.toNetwork(friendlyByteBuf, type);
            friendlyByteBuf.writeIdentifier(type.powerupThatShouldNotBeActiveLocation);
        }
    }
}
