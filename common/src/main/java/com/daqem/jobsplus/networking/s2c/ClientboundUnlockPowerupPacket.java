package com.daqem.jobsplus.networking.s2c;

import com.daqem.knot.api.codec.KnotStreamCodecs;
import com.daqem.jobsplus.JobsPlus;
import net.minecraft.network.FriendlyByteBuf;
import com.daqem.knot.api.codec.StreamCodec;
import com.daqem.knot.networking.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record ClientboundUnlockPowerupPacket(ResourceLocation powerupLocation) implements CustomPacketPayload {

    public static final Type<@NotNull ClientboundUnlockPowerupPacket> TYPE = new Type<>(JobsPlus.API.getId("clientbound_unlock_powerup_packet"));

    public static final StreamCodec<FriendlyByteBuf, ClientboundUnlockPowerupPacket> STREAM_CODEC = StreamCodec.composite(
            KnotStreamCodecs.RESOURCE_LOCATION,
            ClientboundUnlockPowerupPacket::powerupLocation,
            ClientboundUnlockPowerupPacket::new
    );

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }
}
