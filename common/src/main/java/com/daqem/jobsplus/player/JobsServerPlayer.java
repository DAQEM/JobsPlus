package com.daqem.jobsplus.player;

import com.daqem.jobsplus.integration.arc.holder.holders.powerup.PowerupInstance;
import com.daqem.jobsplus.level.JobsPlusLevelData;
import com.daqem.jobsplus.player.job.Job;
import com.daqem.jobsplus.player.job.powerup.Powerup;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface JobsServerPlayer extends JobsPlayer {

    ServerPlayer jobsplus$getServerPlayer();

    @Nullable Powerup jobsplus$getPowerup(PowerupInstance powerupInstance);

    JobsPlusLevelData jobsplus$getLevelData();

    void jobsplus$setJobs(List<Job> jobs);

    void jobsplus$setCoinsRaw(double coins);
}
