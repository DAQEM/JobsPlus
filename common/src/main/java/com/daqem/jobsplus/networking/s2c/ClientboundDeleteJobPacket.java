package com.daqem.jobsplus.networking.s2c;

import com.daqem.knot.api.codec.KnotStreamCodecs;
import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.integration.arc.holder.holders.job.JobInstance;
import com.daqem.jobsplus.networking.JobsPlusNetworking;
import net.minecraft.network.FriendlyByteBuf;
import com.daqem.knot.api.codec.StreamCodec;
import com.daqem.knot.networking.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record ClientboundDeleteJobPacket(ResourceLocation jobLocation) implements CustomPacketPayload {

    public static final Type<@NotNull ClientboundDeleteJobPacket> TYPE = new Type<>(JobsPlus.API.getId("clientbound_delete_job_packet"));

    public static final StreamCodec<FriendlyByteBuf, ClientboundDeleteJobPacket> STREAM_CODEC = StreamCodec.composite(
            KnotStreamCodecs.RESOURCE_LOCATION,
            ClientboundDeleteJobPacket::jobLocation,
            ClientboundDeleteJobPacket::new
    );

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }
}