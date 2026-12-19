package com.daqem.jobsplus.networking.s2c;

import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.networking.data.SyncedJobData;
import com.daqem.jobsplus.player.job.Job;
import net.minecraft.network.FriendlyByteBuf;
import com.daqem.knot.api.codec.StreamCodec;
import com.daqem.knot.networking.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

public record ClientboundSyncJobPacket(SyncedJobData job) implements CustomPacketPayload {

    public static final Type<@NotNull ClientboundSyncJobPacket> TYPE = new Type<>(JobsPlus.API.getId("clientbound_sync_job_packet"));

    public static final StreamCodec<FriendlyByteBuf, ClientboundSyncJobPacket> STREAM_CODEC = StreamCodec.composite(
            SyncedJobData.STREAM_CODEC,
            ClientboundSyncJobPacket::job,
            ClientboundSyncJobPacket::new
    );

    public ClientboundSyncJobPacket(Job job) {
        this(SyncedJobData.fromJob(job));
    }

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }
}