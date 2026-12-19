package com.daqem.jobsplus.networking.s2c;

import com.daqem.knot.api.codec.KnotStreamCodecs;
import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.networking.data.SyncedJobData;
import com.daqem.knot.api.codec.ByteBufCodecs;
import com.daqem.knot.api.codec.StreamCodec;
import com.daqem.knot.networking.CustomPacketPayload;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record ClientboundOpenPowerupsScreenPacket(List<SyncedJobData> jobs, double coins,
                                                  ResourceLocation jobLocation) implements CustomPacketPayload {

    public static final Type<@NotNull ClientboundOpenPowerupsScreenPacket> TYPE = new Type<>(JobsPlus.API.getId("clientbound_open_powerups_screen_packet"));

    public static final StreamCodec<FriendlyByteBuf, ClientboundOpenPowerupsScreenPacket> STREAM_CODEC = StreamCodec.composite(
            SyncedJobData.STREAM_CODEC.apply(ByteBufCodecs.list()),
            ClientboundOpenPowerupsScreenPacket::jobs,
            ByteBufCodecs.DOUBLE,
            ClientboundOpenPowerupsScreenPacket::coins,
            KnotStreamCodecs.RESOURCE_LOCATION,
            ClientboundOpenPowerupsScreenPacket::jobLocation,
            ClientboundOpenPowerupsScreenPacket::new
    );

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }
}
