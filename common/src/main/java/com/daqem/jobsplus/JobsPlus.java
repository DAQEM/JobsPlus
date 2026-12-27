package com.daqem.jobsplus;

import com.daqem.arc.api.action.holder.IActionHolder;
import com.daqem.arc.api.player.ArcServerPlayer;
import com.daqem.arc.registry.ArcRegistry;
import com.daqem.jobsplus.command.arguments.EnumArgument;
import com.daqem.jobsplus.command.arguments.JobArgument;
import com.daqem.jobsplus.command.arguments.PowerupArgument;
import com.daqem.jobsplus.config.JobsPlusConfig;
import com.daqem.jobsplus.event.command.EventRegisterCommands;
import com.daqem.jobsplus.event.player.EventPlayerJoin;
import com.daqem.jobsplus.integration.arc.action.type.JobsPlusActionType;
import com.daqem.jobsplus.integration.arc.condition.type.JobsPlusConditionType;
import com.daqem.jobsplus.integration.arc.holder.holders.job.JobManager;
import com.daqem.jobsplus.integration.arc.holder.holders.powerup.PowerupManager;
import com.daqem.jobsplus.integration.arc.holder.type.JobsPlusActionHolderType;
import com.daqem.jobsplus.integration.arc.reward.type.JobsPlusRewardType;
import com.daqem.jobsplus.level.JobsPlusLevelData;
import com.daqem.jobsplus.networking.JobsPlusNetworking;
import com.daqem.jobsplus.player.JobsServerPlayer;
import com.daqem.jobsplus.player.LeaderboardPlayer;
import com.daqem.jobsplus.player.ServerPlayerData;
import com.daqem.jobsplus.player.job.Job;
import com.daqem.knot.Knot;
import com.daqem.knot.events.EventResult;
import com.mojang.serialization.OptionalDynamic;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.MutableComponent;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

public class JobsPlus {
    public static final String MOD_ID = "jobsplus";
    public static final Knot API = new Knot(MOD_ID);

    public static void init() {
        JobsPlusConfig.init();
        JobsPlusNetworking.init();

        registerEvents();
        initRegistry();
        registerCommandArgumentTypes();
        Knot.RELOAD_REGISTRY.registerData(API.getId("jobs"), new JobManager());
        Knot.RELOAD_REGISTRY.registerData(API.getId("powerups"), new PowerupManager());
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void registerCommandArgumentTypes() {
        Knot.COMMAND_ARGUMENT_REGISTRY.register(API.getId("job"), JobArgument.class, SingletonArgumentInfo.contextFree(JobArgument::job));
        Knot.COMMAND_ARGUMENT_REGISTRY.register(API.getId("powerup"), PowerupArgument.class, SingletonArgumentInfo.contextFree(PowerupArgument::powerup));
        Knot.COMMAND_ARGUMENT_REGISTRY.register(API.getId("enum"), EnumArgument.class, new EnumArgument.Info());
    }

    private static void initRegistry() {
        ArcRegistry.init();

        JobsPlusActionType.init();
        JobsPlusRewardType.init();
        JobsPlusConditionType.init();
        JobsPlusActionHolderType.init();
    }

    private static void registerEvents() {
        EventRegisterCommands.registerEvent();
        EventPlayerJoin.registerEvent();

        Knot.Events.Player.PLAYER_CLONE.register((oldPlayer, newPlayer, wasDeath) -> {
            if (oldPlayer instanceof JobsServerPlayer oldJobsServerPlayer && newPlayer instanceof JobsServerPlayer newJobsServerPlayer) {
                newJobsServerPlayer.jobsplus$setJobs(oldJobsServerPlayer.jobsplus$getJobs());
                newJobsServerPlayer.jobsplus$setCoinsRaw(oldJobsServerPlayer.jobsplus$getCoins());
                newJobsServerPlayer.jobsplus$setExpEnabled(oldJobsServerPlayer.jobsplus$isExpEnabled());
                newJobsServerPlayer.jobsplus$setCoinsEnabled(oldJobsServerPlayer.jobsplus$isCoinsEnabled());

                newJobsServerPlayer.jobsplus$getJobs().forEach(job -> {
                    job.setPlayer(newJobsServerPlayer);
                    job.markPowerupsDirty();
                });

                if (newPlayer instanceof ArcServerPlayer arcServerPlayer) {
                    List<IActionHolder> iActionHolders = newJobsServerPlayer.jobsplus$getActionHolders();
                    arcServerPlayer.arc$addActionHolders(new ArrayList<>(iActionHolders));
                }
            }
        });

        Knot.Events.Player.CHANGE_DIMENSION.register((player, from, to) -> {
            if (player instanceof JobsServerPlayer jobsServerPlayer) {
                jobsServerPlayer.jobsplus$getJobs().forEach(Job::markPowerupsDirty);
            }
        });

        Knot.Events.Player.SAVE_DATA.register((player, output) -> {
            if (player instanceof JobsServerPlayer jobsServerPlayer) {
                output.store("JobsPlus", ServerPlayerData.CODEC, new ServerPlayerData(
                        jobsServerPlayer.jobsplus$getJobs(),
                        jobsServerPlayer.jobsplus$getCoins()
                ));
            }
        });

        Knot.Events.Player.LOAD_DATA.register((player, input) -> {
            if (player instanceof JobsServerPlayer jobsServerPlayer) {
                input.read("JobsPlus", ServerPlayerData.CODEC).ifPresent(serverPlayerData -> {
                    List<Job> loadedJobs = serverPlayerData.jobs().stream()
                            .filter(job -> job.getJobInstance() != null)
                            .peek(job -> job.setPlayer(jobsServerPlayer))
                            .collect(Collectors.toCollection(ArrayList::new));
                    jobsServerPlayer.jobsplus$setJobs(loadedJobs);
                    jobsServerPlayer.jobsplus$setCoinsRaw(serverPlayerData.coins());

                    if (player instanceof ArcServerPlayer arcServerPlayer) {
                        arcServerPlayer.arc$addActionHolders(jobsServerPlayer.jobsplus$getActionHolders());
                    }
                });

                jobsServerPlayer.jobsplus$getLevelData().jobsplus$validateAndSync(player, jobsServerPlayer.jobsplus$getJobs());
            }
        });

        Knot.Events.Server.Tick.SERVER_PLAYER_POST.register(player -> {
            if (player instanceof JobsServerPlayer jobsServerPlayer) {
                for (Job job : jobsServerPlayer.jobsplus$getJobs()) {
                    job.tick();

                    MutableComponent msg = job.getExperienceGainMessage();
                    if (msg != null) {
                        player.sendSystemMessage(msg, true);
                    }
                    job.getExpCollector().clear();
                }
            }
        });

        Knot.Events.Entity.PLAYER_DEATH.register((player, source) -> {
            if (player instanceof JobsServerPlayer jobsServerPlayer && JobsPlusConfig.loseExpOnDeath.get()) {
                Double percentLoss = JobsPlusConfig.expLossPercentage.get();
                jobsServerPlayer.jobsplus$getJobs().forEach(job -> job.setExperience(job.getExperience() * (1.0 - percentLoss)));
            }
            return EventResult.PASS;
        });

        Knot.Events.Server.LEVEL_DATA_LOAD.register((levelData, input) -> {
            OptionalDynamic<?> optionalDynamic = input.get("JobsPlusLeaderboard");

            List<LeaderboardPlayer> players = optionalDynamic.get("players")
                    .asStream()
                    .map(LeaderboardPlayer::deserialize)
                    .toList();

            if (levelData instanceof JobsPlusLevelData data) {
                data.jobsplus$setPlayerJobEntries(players.stream()
                        .collect(HashMap::new, (map, player) ->
                                map.computeIfAbsent(player.getUuid(), k -> new HashMap<>()).put(player.getJobLocation(), player), HashMap::putAll)
                );
            }
        });

        Knot.Events.Server.LEVEL_DATA_SAVE.register((levelData, tag) -> {
            if (levelData instanceof JobsPlusLevelData data) {
                CompoundTag leaderboardTag = new CompoundTag();
                ListTag playersTag = new ListTag();
                data.jobsplus$getPlayerJobEntries().values().forEach(jobMap ->
                        jobMap.values().forEach(player -> playersTag.add(player.toNbt()))
                );
                leaderboardTag.put("players", playersTag);
                tag.put("JobsPlusLeaderboard", leaderboardTag);
            }
        });
    }

    public static String formatCoin(double coins) {
        return formatNumber(coins, JobsPlusConfig.coinFormat.get());
    }

    public static String formatExp(double exp) {
        return formatNumber(exp, JobsPlusConfig.expFormat.get());
    }

    public static String formatNumber(double number, String pattern) {
        DecimalFormat df = new DecimalFormat(pattern);
        df.setMinimumFractionDigits(0);
        return df.format(number);
    }
}
