package com.daqem.jobsplus.mixin.client;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.daqem.jobsplus.client.player.SeenPlayersHolder;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;

@Mixin(ClientPacketListener.class)
public abstract class MixinClientPacketListener implements SeenPlayersHolder {

    @Unique
    private final Map<UUID, PlayerInfo> jobsplus$seenPlayers = new HashMap<>();

    @Shadow
    public abstract @Nullable PlayerInfo getPlayerInfo(UUID uniqueId);

    @Override
    public Map<UUID, PlayerInfo> jobsplus$getSeenPlayers() {
        return this.jobsplus$seenPlayers;
    }

    @Inject(
            method = "handlePlayerInfoRemove(Lnet/minecraft/network/protocol/game/ClientboundPlayerInfoRemovePacket;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V",
                    shift = At.Shift.AFTER
            )
    )
    public void handlePlayerInfoRemove(ClientboundPlayerInfoRemovePacket packet, CallbackInfo ci) {
        for (UUID uuid : packet.profileIds()) {
            PlayerInfo playerInfo = this.getPlayerInfo(uuid);
            if (playerInfo != null) {
                this.jobsplus$seenPlayers.put(uuid, playerInfo);
            }
        }
    }
}
