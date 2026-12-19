package com.daqem.jobsplus.client.networking;

import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.integration.arc.holder.holders.job.JobInstance;
import com.daqem.jobsplus.networking.data.SyncedJobData;
import com.daqem.jobsplus.networking.s2c.ClientboundSyncJobPacket;
import com.daqem.jobsplus.player.JobsPlayer;
import com.daqem.jobsplus.player.job.Job;
import com.daqem.knot.networking.ClientboundContext;
import org.jetbrains.annotations.NotNull;

public class ClientboundSyncJobPacketHandler {

    public static void handle(@NotNull ClientboundSyncJobPacket packet, ClientboundContext context) {
        if (context.player() instanceof JobsPlayer jobsPlayer) {
            SyncedJobData syncedJobData = packet.job();
            Job syncedJob = syncedJobData.toJob();
            if (syncedJob == null) {
                JobsPlus.API.LOGGER.warn("Received sync packet for unknown job: {}", syncedJobData.jobLocation());
                return;
            }

            JobInstance jobInstance = syncedJob.getJobInstance();
            Job localJob = jobsPlayer.jobsplus$getJob(jobInstance);

            // If the job doesn't exist on the client yet, create it
            if (localJob == null) {
                localJob = jobsPlayer.jobsplus$addNewJob(jobInstance);
            }

            // Update the local job instance with the server's data
            if (localJob != null) {
                localJob.setLevel(syncedJob.getLevel());
                localJob.setExperience(syncedJob.getExperience(), false, false);

                // Sync the Powerup Manager
                // Clear existing powerups to ensure we have an exact match of the server state
                localJob.getPowerupManager().clearPowerups();
                localJob.getPowerupManager().addPowerups(syncedJob.getPowerupManager().getAllPowerups());
            }
        }
    }
}