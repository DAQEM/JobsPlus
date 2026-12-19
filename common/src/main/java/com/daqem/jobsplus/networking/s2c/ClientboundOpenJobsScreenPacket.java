package com.daqem.jobsplus.networking.s2c;

import java.util.List;

import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.networking.data.SyncedJobData;
import net.minecraft.network.codec.ByteBufCodecs;
import org.jetbrains.annotations.NotNull;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ClientboundOpenJobsScreenPacket(List<SyncedJobData> jobs, double coins) implements CustomPacketPayload {

    public static final Type<@NotNull ClientboundOpenJobsScreenPacket> TYPE = new Type<>(JobsPlus.API.getId("clientbound_open_jobs_screen_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundOpenJobsScreenPacket> STREAM_CODEC = StreamCodec.composite(
            SyncedJobData.STREAM_CODEC.apply(ByteBufCodecs.list()),
            ClientboundOpenJobsScreenPacket::jobs,
            ByteBufCodecs.DOUBLE,
            ClientboundOpenJobsScreenPacket::coins,
            ClientboundOpenJobsScreenPacket::new
    );

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }
}
