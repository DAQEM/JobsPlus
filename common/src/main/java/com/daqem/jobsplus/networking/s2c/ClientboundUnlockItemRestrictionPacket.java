package com.daqem.jobsplus.networking.s2c;

import com.daqem.knot.api.codec.KnotStreamCodecs;
import com.daqem.jobsplus.JobsPlus;
import net.minecraft.network.FriendlyByteBuf;
import com.daqem.knot.api.codec.StreamCodec;
import com.daqem.knot.networking.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record ClientboundUnlockItemRestrictionPacket(
        ResourceLocation itemRestrictionLocation) implements CustomPacketPayload {

    public static final Type<@NotNull ClientboundUnlockItemRestrictionPacket> TYPE = new Type<>(JobsPlus.API.getId("clientbound_unlock_item_restriction_packet"));

    public static final StreamCodec<FriendlyByteBuf, ClientboundUnlockItemRestrictionPacket> STREAM_CODEC = StreamCodec.composite(
            KnotStreamCodecs.RESOURCE_LOCATION,
            ClientboundUnlockItemRestrictionPacket::itemRestrictionLocation,
            ClientboundUnlockItemRestrictionPacket::new
    );

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }
}
