package com.daqem.jobsplus.event.player;

import com.daqem.jobsplus.networking.s2c.ClientboundSyncJobPacket;
import com.daqem.jobsplus.player.JobsServerPlayer;
import com.daqem.knot.Knot;

public class EventPlayerJoin {

    public static void registerEvent() {
        Knot.Events.Player.PLAYER_JOIN.register(player -> {
            if (player instanceof JobsServerPlayer serverPlayer) {
                serverPlayer.jobsplus$getJobs().stream()
                        .filter(job -> job != null && job.getJobInstance() != null)
                        .forEach(job -> Knot.NETWORKING.sendToPlayer(player, new ClientboundSyncJobPacket(job)));
            }
        });
    }
}
