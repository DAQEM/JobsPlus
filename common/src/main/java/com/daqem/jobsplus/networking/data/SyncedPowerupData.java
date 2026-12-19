package com.daqem.jobsplus.networking.data;

import com.daqem.jobsplus.integration.arc.holder.holders.powerup.PowerupInstance;
import com.daqem.jobsplus.player.job.powerup.Powerup;
import com.daqem.jobsplus.player.job.powerup.PowerupState;
import com.daqem.knot.api.codec.KnotStreamCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public record SyncedPowerupData(ResourceLocation powerupLocation, PowerupState state) {

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncedPowerupData> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC,
            SyncedPowerupData::powerupLocation,
            KnotStreamCodecs.enumCodec(PowerupState.class),
            SyncedPowerupData::state,
            SyncedPowerupData::new
    );

    public static SyncedPowerupData fromPowerup(Powerup powerup) {
        return new SyncedPowerupData(powerup.getPowerupInstance().getIdentifier(), powerup.getState());
    }

    public @Nullable Powerup toPowerup() {
        PowerupInstance powerupInstance = PowerupInstance.of(this.powerupLocation);
        if (powerupInstance == null) {
            return null;
        }
        return new Powerup(powerupInstance, this.state);
    }
}
