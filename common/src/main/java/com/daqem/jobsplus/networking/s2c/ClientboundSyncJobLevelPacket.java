package com.daqem.jobsplus.networking.s2c;

import com.daqem.jobsplus.JobsPlus;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record ClientboundSyncJobLevelPacket(ResourceLocation jobLocation, int level,
                                            double experience) implements CustomPacketPayload {

    public static final Type<@NotNull ClientboundSyncJobLevelPacket> TYPE = new Type<>(JobsPlus.API.getId("clientbound_sync_job_level_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundSyncJobLevelPacket> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC,
            ClientboundSyncJobLevelPacket::jobLocation,
            ByteBufCodecs.INT,
            ClientboundSyncJobLevelPacket::level,
            ByteBufCodecs.DOUBLE,
            ClientboundSyncJobLevelPacket::experience,
            ClientboundSyncJobLevelPacket::new
    );

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }
}