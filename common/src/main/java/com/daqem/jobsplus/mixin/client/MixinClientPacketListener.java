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
import com.daqem.jobsplus.config.JobsPlusClientConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;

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

    @Inject(method = "handleSystemChat(Lnet/minecraft/network/protocol/game/ClientboundSystemChatPacket;)V", at = @At("HEAD"), cancellable = true)
    public void handleSystemChat(ClientboundSystemChatPacket packet, CallbackInfo ci) {
        Component content = packet.content();
        if (content.getContents() instanceof TranslatableContents translatableContents) {
            if (translatableContents.getKey().equals("jobsplus.job.level_up")) {
                Object[] args = translatableContents.getArgs();
                if (args.length > 0 && args[0] instanceof Component nameComponent) {
                    String playerName = nameComponent.getString();
                    Minecraft minecraft = Minecraft.getInstance();
                    if (minecraft.player != null) {
                        boolean isMe = minecraft.player.getName().getString().equals(playerName);
                        if (isMe) {
                            if (!JobsPlusClientConfig.showYourLevelUpChatMessages.get()) {
                                ci.cancel();
                            }
                        } else {
                            if (!JobsPlusClientConfig.showPlayersLevelUpChatMessages.get()) {
                                ci.cancel();
                            }
                        }
                    }
                }
            }

            if (translatableContents.getKey().equals("jobsplus.job.exp.gain")) {
                if (!JobsPlusClientConfig.showExpAboveHotbar.get()) {
                    ci.cancel();
                }
            }
        }
    }
}
