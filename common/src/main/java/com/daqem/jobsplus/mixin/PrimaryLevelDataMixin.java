package com.daqem.jobsplus.mixin;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.daqem.jobsplus.level.JobsPlusLevelData;
import com.daqem.jobsplus.player.LeaderboardPlayer;
import com.daqem.jobsplus.player.job.Job;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.PrimaryLevelData;

@Mixin(PrimaryLevelData.class)
public class PrimaryLevelDataMixin implements JobsPlusLevelData {

    @Unique
    private Map<UUID, Map<ResourceLocation, LeaderboardPlayer>> jobsplus$playerJobEntries = new HashMap<>();
    @Unique
    private final Map<ResourceLocation, List<LeaderboardPlayer>> jobsplus$leaderboardCache = new HashMap<>();
    @Unique
    private final Map<ResourceLocation, Long> jobsplus$leaderboardCacheTime = new HashMap<>();

    @Override
    public Map<UUID, Map<ResourceLocation, LeaderboardPlayer>> jobsplus$getPlayerJobEntries() {
        return this.jobsplus$playerJobEntries;
    }

    @Override
    public void jobsplus$setPlayerJobEntries(Map<UUID, Map<ResourceLocation, LeaderboardPlayer>> entries) {
        this.jobsplus$playerJobEntries = entries;
    }

    @Override
    public void jobsplus$updatePlayerEntry(Player player, Job job) {
        jobsplus$leaderboardCache.remove(job.getJobInstance().getIdentifier());

        if (job.getLevel() > 0) {
            Map<ResourceLocation, LeaderboardPlayer> playerEntries = this.jobsplus$playerJobEntries.computeIfAbsent(player.getUUID(), k -> new HashMap<>());
            LeaderboardPlayer entry = playerEntries.computeIfAbsent(
                    job.getJobInstance().getIdentifier(),
                    k -> new LeaderboardPlayer(player.getUUID(), job.getJobInstance().getIdentifier()));

            entry.setPlayerName(player.getGameProfile().getName());
            entry.setLevel(job.getLevel());
            entry.setExperience(job.getExperience());
        } else {
            jobsplus$removePlayerEntry(player, job);
        }
    }

    @Override
    public void jobsplus$removePlayerEntry(Player player, Job job) {
        jobsplus$leaderboardCache.remove(job.getJobInstance().getIdentifier());

        Map<ResourceLocation, LeaderboardPlayer> playerEntries = this.jobsplus$playerJobEntries.get(player.getUUID());
        if (playerEntries != null) {
            playerEntries.remove(job.getJobInstance().getIdentifier());
            if (playerEntries.isEmpty()) {
                this.jobsplus$playerJobEntries.remove(player.getUUID());
            }
        }
    }

    @Override
    public List<LeaderboardPlayer> jobsplus$getSortedLeaderboard(ResourceLocation jobLocation) {
        long now = System.currentTimeMillis();
        if (jobsplus$leaderboardCache.containsKey(jobLocation) && now - jobsplus$leaderboardCacheTime.getOrDefault(jobLocation, 0L) < 30000) {
            return jobsplus$leaderboardCache.get(jobLocation);
        }

        AtomicInteger rank = new AtomicInteger(1);
        List<LeaderboardPlayer> sorted = this.jobsplus$playerJobEntries.values()
                .stream()
                .filter(entry -> entry.containsKey(jobLocation))
                .map(entry -> entry.get(jobLocation))
                .sorted(Comparator.comparingInt(LeaderboardPlayer::getLevel).thenComparingDouble(LeaderboardPlayer::getExperience).reversed())
                .limit(100)
                .peek(player -> player.setRank(rank.getAndIncrement()))
                .toList();

        jobsplus$leaderboardCache.put(jobLocation, sorted);
        jobsplus$leaderboardCacheTime.put(jobLocation, now);
        return sorted;
    }

    @Override
    public void jobsplus$validateAndSync(Player player, List<Job> currentJobs) {
        Map<ResourceLocation, LeaderboardPlayer> playerEntries = this.jobsplus$playerJobEntries.get(player.getUUID());

        if (playerEntries != null) {
            List<ResourceLocation> jobsToRemove = new ArrayList<>();

            Set<ResourceLocation> currentJobIds = currentJobs.stream()
                    .map(j -> j.getJobInstance().getIdentifier())
                    .collect(Collectors.toSet());

            for (ResourceLocation jobLoc : playerEntries.keySet()) {
                if (!currentJobIds.contains(jobLoc)) {
                    jobsToRemove.add(jobLoc);
                }
            }

            for (ResourceLocation jobLoc : jobsToRemove) {
                playerEntries.remove(jobLoc);
                jobsplus$leaderboardCache.remove(jobLoc);
            }
        }

        for (Job job : currentJobs) {
            this.jobsplus$updatePlayerEntry(player, job);
        }
    }
}
