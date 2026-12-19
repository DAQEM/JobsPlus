package com.daqem.jobsplus.networking.data;

import com.daqem.jobsplus.integration.arc.holder.holders.job.JobInstance;
import com.daqem.jobsplus.player.job.Job;
import com.daqem.jobsplus.player.job.powerup.Powerup;
import com.daqem.knot.api.codec.ByteBufCodecs;
import com.daqem.knot.api.codec.KnotStreamCodecs;
import com.daqem.knot.api.codec.StreamCodec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

public record SyncedJobData(ResourceLocation jobLocation, int level, double experience, List<SyncedPowerupData> powerups) {

    public static final StreamCodec<FriendlyByteBuf, SyncedJobData> STREAM_CODEC = StreamCodec.composite(
            KnotStreamCodecs.RESOURCE_LOCATION,
            SyncedJobData::jobLocation,
            ByteBufCodecs.INT,
            SyncedJobData::level,
            ByteBufCodecs.DOUBLE,
            SyncedJobData::experience,
            SyncedPowerupData.STREAM_CODEC.apply(ByteBufCodecs.list()),
            SyncedJobData::powerups,
            SyncedJobData::new
    );

    public static SyncedJobData fromJob(Job job) {
        List<SyncedPowerupData> powerups = job.getPowerupManager().getAllPowerups().stream()
                .filter(powerup -> powerup != null && powerup.getPowerupInstance() != null)
                .map(SyncedPowerupData::fromPowerup)
                .toList();
        return new SyncedJobData(job.getJobInstance().getIdentifier(), job.getLevel(), job.getExperience(), powerups);
    }

    public static List<SyncedJobData> fromJobs(List<Job> jobs) {
        return jobs.stream()
                .filter(job -> job != null && job.getJobInstance() != null)
                .map(SyncedJobData::fromJob)
                .toList();
    }

    public @Nullable Job toJob() {
        JobInstance jobInstance = JobInstance.of(this.jobLocation);
        if (jobInstance == null) {
            return null;
        }
        List<Powerup> resolvedPowerups = this.powerups.stream()
                .map(SyncedPowerupData::toPowerup)
                .filter(Objects::nonNull)
                .toList();
        return new Job(null, jobInstance, this.level, this.experience, resolvedPowerups);
    }

    public static List<Job> toJobs(List<SyncedJobData> syncedJobs) {
        return syncedJobs.stream()
                .map(SyncedJobData::toJob)
                .filter(Objects::nonNull)
                .toList();
    }
}
