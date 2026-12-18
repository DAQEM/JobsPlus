package com.daqem.jobsplus.networking.s2c;

import com.daqem.knot.api.codec.KnotStreamCodecs;
import com.daqem.jobsplus.JobsPlus;
import net.minecraft.network.FriendlyByteBuf;
import com.daqem.knot.api.codec.ByteBufCodecs;
import com.daqem.knot.api.codec.StreamCodec;
import com.daqem.knot.networking.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record ClientboundSyncJobLevelPacket(ResourceLocation jobLocation, int level,
                                            double experience) implements CustomPacketPayload {

    public static final Type<@NotNull ClientboundSyncJobLevelPacket> TYPE = new Type<>(JobsPlus.API.getId("clientbound_sync_job_level_packet"));

    public static final StreamCodec<FriendlyByteBuf, ClientboundSyncJobLevelPacket> STREAM_CODEC = StreamCodec.composite(
            KnotStreamCodecs.RESOURCE_LOCATION,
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