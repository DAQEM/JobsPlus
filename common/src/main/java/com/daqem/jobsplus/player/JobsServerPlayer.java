package com.daqem.jobsplus.player;

import net.minecraft.nbt.CompoundTag;
import com.daqem.jobsplus.integration.arc.holder.holders.powerup.PowerupInstance;
import com.daqem.jobsplus.level.JobsPlusLevelData;
import com.daqem.jobsplus.player.job.Job;
import com.daqem.jobsplus.player.job.powerup.Powerup;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

public interface JobsServerPlayer extends JobsPlayer {

    ServerPlayer jobsplus$getServerPlayer();

    @Nullable Powerup jobsplus$getPowerup(PowerupInstance powerupInstance);

    JobsPlusLevelData jobsplus$getLevelData();

    void jobsplus$copyFrom(ServerPlayer oldPlayer);
    void jobsplus$save(CompoundTag compound);
    void jobsplus$load(CompoundTag compound);
    void jobsplus$tick();
    void jobsplus$markPowerupsDirty();
    void jobsplus$onDeath();
}
