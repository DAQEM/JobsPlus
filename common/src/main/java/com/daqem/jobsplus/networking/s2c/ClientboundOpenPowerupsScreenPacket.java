package com.daqem.jobsplus.networking.s2c;

import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.networking.data.SyncedJobData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record ClientboundOpenPowerupsScreenPacket(List<SyncedJobData> jobs, double coins,
                                                  ResourceLocation jobLocation) implements CustomPacketPayload {

    public static final Type<@NotNull ClientboundOpenPowerupsScreenPacket> TYPE = new Type<>(JobsPlus.API.getId("clientbound_open_powerups_screen_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundOpenPowerupsScreenPacket> STREAM_CODEC = StreamCodec.composite(
            SyncedJobData.STREAM_CODEC.apply(ByteBufCodecs.list()),
            ClientboundOpenPowerupsScreenPacket::jobs,
            ByteBufCodecs.DOUBLE,
            ClientboundOpenPowerupsScreenPacket::coins,
            ResourceLocation.STREAM_CODEC,
            ClientboundOpenPowerupsScreenPacket::jobLocation,
            ClientboundOpenPowerupsScreenPacket::new
    );

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }
}
