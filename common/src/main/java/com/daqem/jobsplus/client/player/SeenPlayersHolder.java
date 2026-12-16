package com.daqem.jobsplus.client.player;

import net.minecraft.client.multiplayer.PlayerInfo;

import java.util.Map;
import java.util.UUID;

/**
 * Implemented on {@link net.minecraft.client.multiplayer.ClientPacketListener}. Minecraft 1.20.1 forgets players as
 * soon as they leave, the leaderboard still needs their skin afterwards.
 */
public interface SeenPlayersHolder {

    /**
     * @return the players that left since the client joined the server, by UUID
     */
    Map<UUID, PlayerInfo> jobsplus$getSeenPlayers();
}
