package com.daqem.jobsplus.mixin;

import com.daqem.jobsplus.networking.s2c.ClientboundSyncJobPacket;
import com.daqem.jobsplus.player.JobsServerPlayer;
import com.daqem.knot.Knot;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerList.class)
public abstract class MixinPlayerList {

    @Inject(at = @At("TAIL"), method = "placeNewPlayer")
    private void jobsplus$placeNewPlayer(Connection connection, ServerPlayer player, CommonListenerCookie cookie, CallbackInfo ci) {
        if (player instanceof JobsServerPlayer serverPlayer) {
            serverPlayer.jobsplus$getJobs().stream()
                    .filter(job -> job != null && job.getJobInstance() != null)
                    .forEach(job -> Knot.NETWORKING.sendToPlayer(player, new ClientboundSyncJobPacket(job)));
        }
    }
}
