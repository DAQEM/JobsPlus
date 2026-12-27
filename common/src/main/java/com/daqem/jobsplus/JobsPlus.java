package com.daqem.jobsplus;

import java.util.List;
import java.util.HashMap;
import com.daqem.jobsplus.level.JobsPlusLevelData;
import com.daqem.jobsplus.player.LeaderboardPlayer;
import com.daqem.jobsplus.player.job.Job;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.OptionalDynamic;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.player.Player;
import com.daqem.jobsplus.command.arguments.JobArgument;
import com.daqem.jobsplus.command.arguments.PowerupArgument;
import com.daqem.jobsplus.command.arguments.EnumArgument;
import com.daqem.jobsplus.player.JobsServerPlayer;
import com.daqem.knot.events.EventResult;
import com.daqem.knot.Knot;

import com.daqem.arc.registry.ArcRegistry;
import com.daqem.jobsplus.config.JobsPlusConfig;
import com.daqem.jobsplus.event.command.EventRegisterCommands;
import com.daqem.jobsplus.event.player.EventPlayerJoin;
import com.daqem.jobsplus.integration.arc.action.type.JobsPlusActionType;
import com.daqem.jobsplus.integration.arc.condition.type.JobsPlusConditionType;
import com.daqem.jobsplus.integration.arc.holder.holders.job.JobManager;
import com.daqem.jobsplus.integration.arc.holder.holders.powerup.PowerupManager;
import com.daqem.jobsplus.integration.arc.holder.type.JobsPlusActionHolderType;
import com.daqem.jobsplus.integration.arc.reward.type.JobsPlusRewardType;
import com.daqem.jobsplus.networking.JobsPlusNetworking;

import java.text.DecimalFormat;

public class JobsPlus {
    public static final String MOD_ID = "jobsplus";
    public static final Knot API = new Knot(MOD_ID);

    public static void init() {
        JobsPlusConfig.init();
        Knot.COMMAND_ARGUMENT_REGISTRY.register(API.getId("job"), JobArgument.class, () -> JobArgument.TYPE);
        Knot.COMMAND_ARGUMENT_REGISTRY.register(API.getId("powerup"), PowerupArgument.class, () -> PowerupArgument.TYPE);
        Knot.COMMAND_ARGUMENT_REGISTRY.register(API.getId("enum"), EnumArgument.class, () -> new EnumArgument.Info());
        JobsPlusNetworking.init();

        registerEvents();
        initRegistry();
        Knot.RELOAD_REGISTRY.registerData(API.getId("jobs"), new JobManager());
        Knot.RELOAD_REGISTRY.registerData(API.getId("powerups"), new PowerupManager());
    }

    private static void initRegistry() {
        ArcRegistry.init();

        JobsPlusActionType.init();
        JobsPlusRewardType.init();
        JobsPlusConditionType.init();
        JobsPlusActionHolderType.init();
    }

    private static void registerEvents() {
        Knot.Events.Player.PLAYER_CLONE.register((previous, player, wasDeath) -> {
            if (player instanceof JobsServerPlayer data) data.jobsplus$copyFrom(previous);
        });
        Knot.Events.Player.SAVE_DATA.register((player, tag) -> {
            if (player instanceof JobsServerPlayer data) data.jobsplus$save(tag);
        });
        Knot.Events.Player.LOAD_DATA.register((player, tag) -> {
            if (player instanceof JobsServerPlayer data) data.jobsplus$load(tag);
        });
        Knot.Events.Server.Tick.SERVER_PLAYER_POST.register(player -> {
            if (player instanceof JobsServerPlayer data) data.jobsplus$tick();
        });
        Knot.Events.Player.CHANGE_DIMENSION.register((player, from, to) -> {
            if (player instanceof JobsServerPlayer data) data.jobsplus$markPowerupsDirty();
        });
        Knot.Events.Entity.PLAYER_DEATH.register((player, source) -> {
            if (player instanceof JobsServerPlayer data) data.jobsplus$onDeath();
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
        Knot.Events.Server.LEVEL_DATA_SAVE.register((levelData, registry, tag) -> {
            if (!(levelData instanceof JobsPlusLevelData data)) return;
            CompoundTag leaderboardTag = new CompoundTag();
            ListTag playersTag = new ListTag();
            data.jobsplus$getPlayerJobEntries().values().forEach(jobMap ->
                    jobMap.values().forEach(player -> playersTag.add(player.toNbt()))
            );
            leaderboardTag.put("players", playersTag);
            tag.put("JobsPlusLeaderboard", leaderboardTag);
        });
        EventRegisterCommands.registerEvent();
        EventPlayerJoin.registerEvent();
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
