package com.daqem.jobsplus.networking.c2s;

import com.daqem.knot.api.codec.KnotStreamCodecs;
import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.player.JobsServerPlayer;
import com.daqem.jobsplus.player.job.Job;
import com.daqem.knot.networking.ServerboundContext;
import net.minecraft.network.FriendlyByteBuf;
import com.daqem.knot.api.codec.StreamCodec;
import com.daqem.knot.networking.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record ServerboundTogglePowerUpPacket(ResourceLocation jobLocation, ResourceLocation powerupLocation) implements CustomPacketPayload {

    public static final Type<@NotNull ServerboundTogglePowerUpPacket> TYPE = new Type<>(JobsPlus.API.getId("serverbound_toggle_powerup_packet"));

    public static final StreamCodec<FriendlyByteBuf, ServerboundTogglePowerUpPacket> STREAM_CODEC = StreamCodec.composite(
            KnotStreamCodecs.RESOURCE_LOCATION,
            ServerboundTogglePowerUpPacket::jobLocation,
            KnotStreamCodecs.RESOURCE_LOCATION,
            ServerboundTogglePowerUpPacket::powerupLocation,
            ServerboundTogglePowerUpPacket::new
    );

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(ServerboundContext context) {
        if (context.player() instanceof JobsServerPlayer serverPlayer) {
            Job job = serverPlayer.jobsplus$getJob(this.jobLocation);
            if (job != null) {
                job.getPowerupManager().getPowerup(this.powerupLocation).ifPresent(powerup -> {
                    job.getPowerupManager().togglePowerup(powerup);
                });
            }
        }
    }
}
