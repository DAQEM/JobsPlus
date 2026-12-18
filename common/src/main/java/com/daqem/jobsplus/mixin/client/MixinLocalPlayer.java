package com.daqem.jobsplus.mixin.client;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.daqem.arc.api.action.holder.IActionHolder;
import com.daqem.jobsplus.integration.arc.holder.holders.job.JobInstance;
import com.daqem.jobsplus.player.JobsPlayer;
import com.daqem.jobsplus.player.job.Job;
import com.mojang.authlib.GameProfile;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

@Mixin(LocalPlayer.class)
public abstract class MixinLocalPlayer extends Player implements JobsPlayer {

    @Unique
    private final Map<ResourceLocation, Job> jobsplus$jobs = new HashMap<>();
    @Unique
    private double jobsplus$coins = 0;

    public MixinLocalPlayer(Level level, BlockPos pos, float yRot, GameProfile gameProfile) {
        super(level, pos, yRot, gameProfile);
    }

    @Override
    public List<Job> jobsplus$getJobs() {
        return jobsplus$jobs.values().stream().toList();
    }

    @Override
    public List<JobInstance> jobsplus$getJobInstances() {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<Job> jobsplus$getInactiveJobs() {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable Job jobsplus$addNewJob(JobInstance jobInstance) {
        if (jobInstance.getIdentifier() == null) return null;
        Job job = jobsplus$getJob(jobInstance);
        if (job == null) {
            job = new Job(this, jobInstance, 1, 0);
            jobsplus$jobs.put(jobInstance.getIdentifier(), job);
            return job;
        }
        return null;
    }

    @Override
    public void jobsplus$removeJob(JobInstance jobInstance) {
        jobsplus$jobs.remove(jobInstance.getIdentifier());
    }

    @Override
    public Job jobsplus$getJob(@Nullable JobInstance jobInstance) {
        if (jobInstance == null) return null;
        return jobsplus$jobs.get(jobInstance.getIdentifier());
    }

    @Override
    public Job jobsplus$getJob(ResourceLocation jobLocation) {
        return jobsplus$getJob(JobInstance.of(jobLocation));
    }

    @Override
    public double jobsplus$getCoins() {
        return jobsplus$coins;
    }

    @Override
    public void jobsplus$addCoins(double coins) {
        this.jobsplus$coins += coins;
    }

    @Override
    public void jobsplus$setCoins(double coins) {
        this.jobsplus$coins = coins;
    }

    @Override
    public String jobsplus$getName() {
        return this.getDisplayName().getString();
    }

    @Override
    public Player jobsplus$getPlayer() {
        return this;
    }

    @Override
    public List<IActionHolder> jobsplus$getActionHolders() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean jobsplus$isExpEnabled() {
        return true;
    }

    @Override
    public void jobsplus$setExpEnabled(boolean enabled) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean jobsplus$isCoinsEnabled() {
        return true;
    }

    @Override
    public void jobsplus$setCoinsEnabled(boolean enabled) {
        throw new UnsupportedOperationException();
    }
}
