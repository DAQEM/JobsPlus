package com.daqem.jobsplus.networking.s2c;

import com.daqem.knot.api.codec.KnotStreamCodecs;
import com.daqem.jobsplus.JobsPlus;
import net.minecraft.network.FriendlyByteBuf;
import com.daqem.knot.api.codec.ByteBufCodecs;
import com.daqem.knot.api.codec.StreamCodec;
import com.daqem.knot.networking.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record ClientboundLevelUpJobPacket(ResourceLocation jobLocation, int level) implements CustomPacketPayload {

    public static final Type<@NotNull ClientboundLevelUpJobPacket> TYPE = new Type<>(JobsPlus.API.getId("clientbound_level_up_job_packet"));

    public static final StreamCodec<FriendlyByteBuf, ClientboundLevelUpJobPacket> STREAM_CODEC = StreamCodec.composite(
            KnotStreamCodecs.RESOURCE_LOCATION,
            ClientboundLevelUpJobPacket::jobLocation,
            ByteBufCodecs.INT,
            ClientboundLevelUpJobPacket::level,
            ClientboundLevelUpJobPacket::new
    );

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }
}
