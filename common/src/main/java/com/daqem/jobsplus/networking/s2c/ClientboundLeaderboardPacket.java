package com.daqem.jobsplus.networking.s2c;

import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.player.LeaderboardPlayer;
import net.minecraft.network.FriendlyByteBuf;
import com.daqem.knot.api.codec.ByteBufCodecs;
import com.daqem.knot.api.codec.StreamCodec;
import com.daqem.knot.networking.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record ClientboundLeaderboardPacket(List<LeaderboardPlayer> leaderboard) implements CustomPacketPayload {

    public static final Type<@NotNull ClientboundLeaderboardPacket> TYPE = new Type<>(JobsPlus.API.getId("clientbound_leaderboard_packet"));

    public static final StreamCodec<FriendlyByteBuf, ClientboundLeaderboardPacket> STREAM_CODEC = StreamCodec.composite(
            LeaderboardPlayer.STREAM_CODEC.apply(ByteBufCodecs.list()),
            ClientboundLeaderboardPacket::leaderboard,
            ClientboundLeaderboardPacket::new
    );

    @Override
    public @NotNull Type<? extends @NotNull CustomPacketPayload> type() {
        return TYPE;
    }
}