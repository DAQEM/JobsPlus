package com.daqem.jobsplus.networking.s2c;

import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.networking.JobsPlusNetworking;
import net.minecraft.network.FriendlyByteBuf;
import com.daqem.knot.api.codec.StreamCodec;
import com.daqem.knot.networking.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

public record ClientboundOpenHudEditorPacket() implements CustomPacketPayload {

    public static final Type<@NotNull ClientboundOpenHudEditorPacket> TYPE = new Type<>(JobsPlus.API.getId("clientbound_open_hud_editor_packet"));

    public static final StreamCodec<FriendlyByteBuf, ClientboundOpenHudEditorPacket> STREAM_CODEC =
            StreamCodec.unit(new ClientboundOpenHudEditorPacket());

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }
}