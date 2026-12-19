package com.daqem.jobsplus.networking.s2c;

import com.daqem.knot.api.codec.KnotStreamCodecs;
import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.networking.data.SyncedJobData;
import com.daqem.knot.api.codec.ByteBufCodecs;
import com.daqem.knot.api.codec.StreamCodec;
import com.daqem.knot.networking.CustomPacketPayload;
import net.minecraft.network.FriendlyByteBuf;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;

public record ClientboundPlayerJobsPacket(UUID playerUUID, List<SyncedJobData> jobs) implements CustomPacketPayload {

    public static final Type<@NotNull ClientboundPlayerJobsPacket> TYPE = new Type<>(JobsPlus.API.getId("clientbound_player_jobs_packet"));

    public static final StreamCodec<FriendlyByteBuf, ClientboundPlayerJobsPacket> STREAM_CODEC = StreamCodec.composite(
            KnotStreamCodecs.UUID,
            ClientboundPlayerJobsPacket::playerUUID,
            SyncedJobData.STREAM_CODEC.apply(ByteBufCodecs.list()),
            ClientboundPlayerJobsPacket::jobs,
            ClientboundPlayerJobsPacket::new
    );

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }
}