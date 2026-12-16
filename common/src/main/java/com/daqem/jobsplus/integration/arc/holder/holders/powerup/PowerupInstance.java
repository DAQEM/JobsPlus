package com.daqem.jobsplus.integration.arc.holder.holders.powerup;

import com.daqem.knot.api.codec.KnotStreamCodecs;
import com.daqem.arc.api.action.holder.AbstractActionHolder;
import com.daqem.arc.api.action.holder.IActionHolderSerializer;
import com.daqem.arc.api.action.holder.IActionHolderType;
import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.config.JobsPlusConfig;
import com.daqem.jobsplus.integration.arc.holder.type.JobsPlusActionHolderType;
import com.daqem.jobsplus.player.job.powerup.PowerupType;
import com.google.gson.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Locale;

public class PowerupInstance extends AbstractActionHolder {

    private final ResourceLocation jobLocation;
    private final @Nullable ResourceLocation parentLocation;
    private final ItemStack icon;
    private final int price;
    private final int requiredLevel;
    private final PowerupType type;

    public PowerupInstance(ResourceLocation location, ResourceLocation jobLocation, @Nullable ResourceLocation parentLocation, ItemStack icon, int price, int requiredLevel, PowerupType type) {
        super(location);
        this.jobLocation = jobLocation;
        this.parentLocation = parentLocation;
        this.icon = icon;
        this.price = price;
        this.requiredLevel = requiredLevel;
        this.type = type;
    }

    public MutableComponent getName() {
        return JobsPlus.API.translatable("powerup." + location.getNamespace() + "." + location.getPath().replace('/', '.') + ".name");
    }

    public MutableComponent getDescription() {
        return JobsPlus.API.translatable("powerup." + location.getNamespace() + "." + location.getPath().replace('/', '.') + ".description");
    }

    public ResourceLocation getJobLocation() {
        return jobLocation;
    }

    public @Nullable ResourceLocation getParentLocation() {
        return parentLocation;
    }

    public ItemStack getIcon() {
        return icon;
    }

    public int getPrice() {
        return Mth.floor(price * JobsPlusConfig.powerupPriceMultiplier.get());
    }

    public int getRequiredLevel() {
        return requiredLevel;
    }

    public PowerupType getPowerupType() {
        return this.type;
    }

    @Override
    public IActionHolderType<?> getType() {
        return JobsPlusActionHolderType.POWERUP_INSTANCE;
    }

    @Nullable
    public static PowerupInstance of(ResourceLocation location) {
        return PowerupManager.getInstance().getAllPowerups().get(location);
    }

    public PowerupInstance getParent() {
        return parentLocation == null ? null : PowerupManager.getInstance().getAllPowerups().get(parentLocation);
    }

    public List<PowerupInstance> getChildren() {
        return PowerupManager.getInstance().getAllPowerups().values().stream()
                .filter(powerupInstance -> powerupInstance.getParentLocation() != null && powerupInstance.getParentLocation().equals(this.getIdentifier()))
                .toList();
    }

    public static class Serializer implements JsonDeserializer<PowerupInstance>, IActionHolderSerializer<PowerupInstance> {

        @Override
        public PowerupInstance deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            JsonObject jsonObject = json.getAsJsonObject();
            return fromJson(jsonObject, getIdentifier(jsonObject, "location"));
        }

        @Override
        public PowerupInstance fromJson(JsonObject jsonObject, ResourceLocation resourceLocation) {
            String parentLocation = GsonHelper.getAsString(jsonObject, "parent", null);
            return new PowerupInstance(
                    resourceLocation,
                    getIdentifier(jsonObject, "job"),
                    parentLocation == null ? null : new ResourceLocation(parentLocation),
                    getItemStack(jsonObject, "icon"),
                    GsonHelper.getAsInt(jsonObject, "price"),
                    GsonHelper.getAsInt(jsonObject, "required_level"),
                    PowerupType.valueOf(GsonHelper.getAsString(jsonObject, "type", "basic").toUpperCase(Locale.ROOT))
            );
        }

        @Override
        public PowerupInstance fromNetwork(FriendlyByteBuf friendlyByteBuf, ResourceLocation resourceLocation) {
            return new PowerupInstance(
                    friendlyByteBuf.readResourceLocation(),
                    friendlyByteBuf.readResourceLocation(),
                    friendlyByteBuf.readBoolean() ? friendlyByteBuf.readResourceLocation() : null,
                    KnotStreamCodecs.ITEM_STACK.decode(friendlyByteBuf),
                    friendlyByteBuf.readInt(),
                    friendlyByteBuf.readInt(),
                    friendlyByteBuf.readEnum(PowerupType.class)
            );
        }

        @Override
        public void toNetwork(FriendlyByteBuf friendlyByteBuf, PowerupInstance powerupInstance) {
            friendlyByteBuf.writeResourceLocation(powerupInstance.getIdentifier());
            friendlyByteBuf.writeResourceLocation(powerupInstance.getJobLocation());
            friendlyByteBuf.writeBoolean(powerupInstance.getParentLocation() != null);
            if (powerupInstance.getParentLocation() != null) {
                friendlyByteBuf.writeResourceLocation(powerupInstance.getParentLocation());
            }
            KnotStreamCodecs.ITEM_STACK.encode(friendlyByteBuf, powerupInstance.getIcon());
            // The raw price, as the client applies the synced price multiplier itself in getPrice()
            friendlyByteBuf.writeInt(powerupInstance.price);
            friendlyByteBuf.writeInt(powerupInstance.getRequiredLevel());
            friendlyByteBuf.writeEnum(powerupInstance.getPowerupType());
            IActionHolderSerializer.super.toNetwork(friendlyByteBuf, powerupInstance);
        }
    }
}
