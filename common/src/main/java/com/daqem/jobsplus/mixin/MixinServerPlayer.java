package com.daqem.jobsplus.mixin;

import com.daqem.arc.api.action.holder.IActionHolder;
import com.daqem.arc.api.player.ArcServerPlayer;
import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.config.JobsPlusConfig;
import com.daqem.jobsplus.integration.arc.holder.holders.job.JobInstance;
import com.daqem.jobsplus.integration.arc.holder.holders.job.JobManager;
import com.daqem.jobsplus.integration.arc.holder.holders.powerup.PowerupInstance;
import com.daqem.jobsplus.level.JobsPlusLevelData;
import com.daqem.jobsplus.level.JobsPlusServerLevel;
import com.daqem.jobsplus.networking.s2c.ClientboundDeleteJobPacket;
import com.daqem.jobsplus.player.JobsServerPlayer;
import com.daqem.jobsplus.player.ServerPlayerData;
import com.daqem.jobsplus.player.job.Job;
import com.daqem.jobsplus.player.job.powerup.Powerup;
import com.daqem.knot.Knot;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.*;
import java.util.stream.Collectors;

@Mixin(ServerPlayer.class)
public abstract class MixinServerPlayer extends Player implements JobsServerPlayer {

    @Shadow public abstract void sendSystemMessage(Component component, boolean bl);

    @Unique
    private List<Job> jobsplus$jobs = new ArrayList<>();
    @Unique
    private double jobsplus$coins = 0;
    @Unique
    private boolean jobsplus$isExpEnabled = true;
    @Unique
    private boolean jobsplus$isCoinsEnabled = true;

    public MixinServerPlayer(Level level, BlockPos pos, float yRot, GameProfile gameProfile) {
        super(level, pos, yRot, gameProfile);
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
    public Job jobsplus$getJob(ResourceLocation jobLocation) {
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

    @Inject(at = @At("TAIL"), method = "restoreFrom(Lnet/minecraft/server/level/ServerPlayer;Z)V")
    public void restoreFrom(ServerPlayer oldPlayer, boolean restoreAll, CallbackInfo ci) {
        if (oldPlayer instanceof JobsServerPlayer oldJobsServerPlayer) {
            this.jobsplus$jobs = oldJobsServerPlayer.jobsplus$getJobs();
            this.jobsplus$coins = oldJobsServerPlayer.jobsplus$getCoins();
            this.jobsplus$isExpEnabled = oldJobsServerPlayer.jobsplus$isExpEnabled();
            this.jobsplus$isCoinsEnabled = oldJobsServerPlayer.jobsplus$isCoinsEnabled();

            this.jobsplus$jobs.forEach(job -> {
                job.setPlayer(this);
                job.markPowerupsDirty();
            });

            if (jobsplus$getServerPlayer() instanceof ArcServerPlayer arcServerPlayer) {
                List<IActionHolder> iActionHolders = this.jobsplus$getActionHolders();
                arcServerPlayer.arc$addActionHolders(new ArrayList<>(iActionHolders));
            }
        }
    }

    @Inject(at = @At("TAIL"), method = "triggerDimensionChangeTriggers")
    private void triggerDimensionChangeTriggers(ServerLevel oldLevel, CallbackInfo ci) {
        this.jobsplus$jobs.forEach(Job::markPowerupsDirty);
    }

    @Inject(at = @At("TAIL"), method = "addAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V")
    public void addAdditionalSaveData(CompoundTag compound, CallbackInfo ci) {
        ServerPlayerData.CODEC.encodeStart(NbtOps.INSTANCE, new ServerPlayerData(
                        this.jobsplus$jobs,
                        this.jobsplus$coins,
                        this.jobsplus$isExpEnabled,
                        this.jobsplus$isCoinsEnabled))
                .resultOrPartial(error -> JobsPlus.API.LOGGER.error("Failed to save Jobs+ data of player {}: {}", this.getStringUUID(), error))
                .ifPresent(tag -> compound.put("JobsPlus", tag));
    }

    @Inject(at = @At("TAIL"), method = "readAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V")
    public void readAdditionalSaveData(CompoundTag compound, CallbackInfo ci) {
        Optional.ofNullable(compound.get("JobsPlus")).flatMap(tag -> ServerPlayerData.CODEC.parse(NbtOps.INSTANCE, tag)
                .resultOrPartial(error -> JobsPlus.API.LOGGER.error("Failed to load Jobs+ data of player {}: {}", this.getStringUUID(), error))
        ).ifPresent(serverPlayerData -> {
            this.jobsplus$jobs = serverPlayerData.jobs().stream()
                    .filter(job -> job.getJobInstance() != null)
                    .peek(job -> job.setPlayer(this))
                    .collect(Collectors.toCollection(ArrayList::new));
            this.jobsplus$coins = serverPlayerData.coins();
            this.jobsplus$isExpEnabled = serverPlayerData.isExpEnabled();
            this.jobsplus$isCoinsEnabled = serverPlayerData.isCoinsEnabled();

            if (jobsplus$getServerPlayer() instanceof ArcServerPlayer arcServerPlayer) {
                arcServerPlayer.arc$addActionHolders(this.jobsplus$getActionHolders());
            }
        });

        jobsplus$getLevelData().jobsplus$validateAndSync(this, this.jobsplus$jobs);
    }

    @Inject(at = @At("TAIL"), method = "tick()V")
    public void tickTail(CallbackInfo ci) {
        for (Job job : jobsplus$jobs) {
            job.tick();

            MutableComponent msg = job.getExperienceGainMessage();
            if (msg != null) {
                this.sendSystemMessage(msg, true);
            }
            job.getExpCollector().clear();
        }
    }

    @Inject(at = @At("HEAD"), method = "die(Lnet/minecraft/world/damagesource/DamageSource;)V")
    public void dieHead(DamageSource source, CallbackInfo ci) {
        if (JobsPlusConfig.loseExpOnDeath.get()) {
            Double percentLoss = JobsPlusConfig.expLossPercentage.get();
            jobsplus$jobs.forEach(job -> job.setExperience(job.getExperience() * (1.0 - percentLoss)));
        }
    }
}