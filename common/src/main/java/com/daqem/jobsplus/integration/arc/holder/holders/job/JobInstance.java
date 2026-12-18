package com.daqem.jobsplus.integration.arc.holder.holders.job;

import com.daqem.knot.api.codec.KnotStreamCodecs;
import com.daqem.arc.api.action.holder.AbstractActionHolder;
import com.daqem.arc.api.action.holder.IActionHolderSerializer;
import com.daqem.arc.api.action.holder.IActionHolderType;
import com.daqem.arc.data.ActionHolderManager;
import com.daqem.itemrestrictions.data.ItemRestriction;
import com.daqem.itemrestrictions.data.ItemRestrictionManager;
import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.config.JobsPlusConfig;
import com.daqem.jobsplus.integration.arc.condition.conditions.job.IJobCondition;
import com.daqem.jobsplus.integration.arc.holder.holders.powerup.PowerupInstance;
import com.daqem.jobsplus.integration.arc.holder.type.JobsPlusActionHolderType;
import com.google.gson.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class JobInstance extends AbstractActionHolder {

    private final double price;
    private final String color;
    private final ItemStack icon;

    public JobInstance(ResourceLocation location, double price, String color, ItemStack icon) {
        super(location);
        this.price = price;
        this.color = color;
        this.icon = icon;
    }

    public double getPrice() {
        return Mth.floor(price * JobsPlusConfig.jobPriceMultiplier.get());
    }

    public MutableComponent getName() {
        return JobsPlus.API.translatable("job." + location.getNamespace() + "." + location.getPath() + ".name");
    }

    public MutableComponent getDescription() {
        return JobsPlus.API.translatable("job." + location.getNamespace() + "." + location.getPath() + ".description");
    }

    public List<PowerupInstance> getPowerups() {
        return ActionHolderManager.getInstance().getActionHolders().stream()
                .filter(actionHolder -> actionHolder instanceof PowerupInstance powerupInstance && powerupInstance.getJobLocation().equals(location))
                .map(actionHolder -> (PowerupInstance) actionHolder)
                .collect(Collectors.toList());
    }

    public int getColorDecimal() {
        return Integer.parseInt(color.replace("#", ""), 16);
    }

    public ItemStack getIconItem() {
        return icon;
    }

    /**
     * @return a map of item restrictions and their corresponding required levels for this job instance
     */
    public Map<ItemRestriction, Integer> getItemRestrictions() {
        return ItemRestrictionManager.getInstance().getItemRestrictions().stream()
                .filter(itemRestriction -> itemRestriction.getConditions().stream()
                        .anyMatch(condition -> condition instanceof IJobCondition jobCondition && jobCondition.getJobLocation().equals(location)))
                .collect(Collectors.toMap(
                        itemRestriction -> new ItemRestriction(
                                itemRestriction.getIdentifier(),
                                itemRestriction.getIcon().isEmpty() ? null : itemRestriction.getIcon(),
                                new ArrayList<>(itemRestriction.getRestrictionTypes()),
                                new ArrayList<>(itemRestriction.getConditions()),
                                itemRestriction.isClientSide()
                        ),
                        itemRestriction -> itemRestriction.getConditions().stream()
                                .filter(condition -> condition instanceof IJobCondition)
                                .map(iCondition -> ((IJobCondition) iCondition).getRequiredLevel())
                                .max(Integer::compareTo)
                                .orElse(0)
                ));
    }

    @Override
    public IActionHolderType<?> getType() {
        return JobsPlusActionHolderType.JOB_INSTANCE;
    }

    @Nullable
    public static JobInstance of(ResourceLocation location) {
        return JobManager.getInstance().getJobs().get(location);
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof JobInstance jobInstance && jobInstance.location.equals(location);
    }

    @Override
    public int hashCode() {
        return location.hashCode();
    }


    public static class Serializer implements JsonDeserializer<JobInstance>, IActionHolderSerializer<JobInstance> {

        @Override
        public JobInstance deserialize(JsonElement element, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            JsonObject jsonObject = element.getAsJsonObject();
            return fromJson(jsonObject, getIdentifier(jsonObject, "location"));
        }

        @Override
        public JobInstance fromJson(JsonObject jsonObject, ResourceLocation resourceLocation) {
            return new JobInstance(
                    resourceLocation,
                    GsonHelper.getAsDouble(jsonObject, "price"),
                    GsonHelper.getAsString(jsonObject, "color"),
                    getItemStack(jsonObject, "icon"));
        }

        public JobInstance fromNetwork(FriendlyByteBuf friendlyByteBuf, ResourceLocation resourceLocation) {
            return new JobInstance(
                    friendlyByteBuf.readResourceLocation(),
                    friendlyByteBuf.readDouble(),
                    friendlyByteBuf.readUtf(),
                    KnotStreamCodecs.ITEM_STACK.decode(friendlyByteBuf)
            );
        }

        public void toNetwork(FriendlyByteBuf friendlyByteBuf, JobInstance jobInstance) {
            friendlyByteBuf.writeResourceLocation(jobInstance.location);
            friendlyByteBuf.writeDouble(jobInstance.price);
            friendlyByteBuf.writeUtf(jobInstance.color);
            KnotStreamCodecs.ITEM_STACK.encode(friendlyByteBuf, jobInstance.icon);
            IActionHolderSerializer.super.toNetwork(friendlyByteBuf, jobInstance);
        }
    }
}
