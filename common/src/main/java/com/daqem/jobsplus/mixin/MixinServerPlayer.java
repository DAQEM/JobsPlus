package com.daqem.jobsplus.mixin;

import com.daqem.arc.api.action.holder.IActionHolder;
import com.daqem.jobsplus.integration.arc.holder.holders.job.JobInstance;
import com.daqem.jobsplus.integration.arc.holder.holders.job.JobManager;
import com.daqem.jobsplus.integration.arc.holder.holders.powerup.PowerupInstance;
import com.daqem.jobsplus.level.JobsPlusLevelData;
import com.daqem.jobsplus.level.JobsPlusServerLevel;
import com.daqem.jobsplus.networking.s2c.ClientboundDeleteJobPacket;
import com.daqem.jobsplus.player.JobsServerPlayer;
import com.daqem.jobsplus.player.job.Job;
import com.daqem.jobsplus.player.job.powerup.Powerup;
import com.daqem.knot.Knot;
import com.mojang.authlib.GameProfile;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.*;
import java.util.stream.Collectors;

@Mixin(ServerPlayer.class)
public abstract class MixinServerPlayer extends Player implements JobsServerPlayer {

    @Unique
    private List<Job> jobsplus$jobs = new ArrayList<>();
    @Unique
    private double jobsplus$coins = 0;
    @Unique
    private boolean jobsplus$isExpEnabled = true;
    @Unique
    private boolean jobsplus$isCoinsEnabled = true;

    public MixinServerPlayer(Level level, GameProfile gameProfile) {
        super(level, gameProfile);
    }

    @Override
    public List<Job> jobsplus$getJobs() {
        return jobsplus$jobs;
    }

    @Override
    public List<JobInstance> jobsplus$getJobInstances() {
        return jobsplus$jobs.stream().map(Job::getJobInstance).toList();
    }

    @Override
    public List<Job> jobsplus$getInactiveJobs() {
        return JobManager.getInstance().getJobs().values().stream()
                .filter(jobInstance -> !jobsplus$getJobInstances().contains(jobInstance))
                .map(jobInstance -> new Job(this, jobInstance))
                .toList();
    }

    @Override
    public @Nullable Job jobsplus$addNewJob(@NotNull JobInstance jobInstance) {
        if (jobInstance.getIdentifier() == null) return null;
        Job job = jobsplus$getJob(jobInstance);
        if (job == null) {
            job = new Job(this, jobInstance, 1, 0);
            jobsplus$jobs.add(job);
            job.markPowerupsDirty();
            return job;
        }
        return null;
    }

    @Override
    public void jobsplus$removeJob(JobInstance jobInstance) {
        Job job = jobsplus$getJob(jobInstance);
        if (job != null) {
            job.dispose();
            jobsplus$jobs.remove(job);
            jobsplus$getLevelData().jobsplus$removePlayerEntry(this, job);
            Knot.NETWORKING.sendToPlayer(jobsplus$getServerPlayer(), new ClientboundDeleteJobPacket(jobInstance.getIdentifier()));
        }
    }

    @Override
    public @Nullable Job jobsplus$getJob(@Nullable JobInstance jobLocation) {
        if (jobLocation == null) return null;
        return this.jobsplus$jobs.stream()
                .filter(job -> job.getJobInstance().getIdentifier().equals(jobLocation.getIdentifier()))
                .findFirst()
                .orElse(null);
    }

    @Override
    public Job jobsplus$getJob(Identifier jobLocation) {
        return this.jobsplus$jobs.stream()
                .filter(job -> job.getJobInstance().getIdentifier().equals(jobLocation))
                .findFirst()
                .orElse(null);
    }

    @Override
    public @Nullable Powerup jobsplus$getPowerup(PowerupInstance powerupInstance) {
        return jobsplus$getJobs().stream()
                .map(Job::getPowerupManager)
                .flatMap(powerupManager -> powerupManager.getAllPowerups().stream())
                .filter(powerup -> powerup.getPowerupInstance().getIdentifier().equals(powerupInstance.getIdentifier()))
                .findFirst()
                .orElse(null);
    }

    @Override
    public JobsPlusLevelData jobsplus$getLevelData() {
        return ((JobsPlusServerLevel) Objects.requireNonNull(Objects.requireNonNull(this.level().getServer()).getLevel(Level.OVERWORLD))).jobsplus$getLevelData();
    }

    @Override
    public double jobsplus$getCoins() {
        return jobsplus$coins;
    }

    @Override
    public void jobsplus$addCoins(double coins) {
        this.jobsplus$setCoins(Mth.clamp(this.jobsplus$coins + coins, 0, Double.MAX_VALUE));
    }

    @Override
    public void jobsplus$setCoins(double coins) {
        if (this.jobsplus$isCoinsEnabled) {
            this.jobsplus$coins = Math.max(0, coins);
        }
    }

    @Override
    public List<IActionHolder> jobsplus$getActionHolders() {
        return jobsplus$jobs.stream()
                .flatMap(job -> job.getActiveHolders().stream())
                .collect(Collectors.toList());
    }

    @Override
    public ServerPlayer jobsplus$getServerPlayer() {
        //noinspection DataFlowIssue
        return (ServerPlayer) (Object) this;
    }

    @Override
    public String jobsplus$getName() {
        return super.getName().getString();
    }

    @Override
    public Player jobsplus$getPlayer() {
        return jobsplus$getServerPlayer();
    }

    @Override
    public boolean jobsplus$isExpEnabled() {
        return jobsplus$isExpEnabled;
    }

    @Override
    public void jobsplus$setExpEnabled(boolean enabled) {
        this.jobsplus$isExpEnabled = enabled;
    }

    @Override
    public boolean jobsplus$isCoinsEnabled() {
        return jobsplus$isCoinsEnabled;
    }

    @Override
    public void jobsplus$setCoinsEnabled(boolean enabled) {
        this.jobsplus$isCoinsEnabled = enabled;
    }

    @Override
    public void jobsplus$setJobs(List<Job> jobs) {
        this.jobsplus$jobs = jobs;
    }

    @Override
    public void jobsplus$setCoinsRaw(double coins) {
        this.jobsplus$coins = coins;
    }
}