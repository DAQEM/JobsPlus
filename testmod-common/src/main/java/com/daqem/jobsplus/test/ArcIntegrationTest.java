package com.daqem.jobsplus.test;

import com.daqem.arc.api.action.IAction;
import com.daqem.arc.api.action.IActionSerializer;
import com.daqem.arc.api.action.data.ActionDataBuilder;
import com.daqem.arc.api.player.ArcPlayer;
import com.daqem.arc.data.ActionData;
import com.daqem.jobsplus.integration.arc.holder.holders.job.JobInstance;
import com.daqem.jobsplus.integration.arc.reward.rewards.job.JobExpReward;
import com.daqem.jobsplus.player.JobsServerPlayer;
import com.daqem.jobsplus.player.job.Job;
import com.daqem.knot.Knot;
import io.netty.buffer.Unpooled;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;

final class ArcIntegrationTest {
    static void register() {
        var serializer = CompletionAction.TYPE.getSerializer();
        Knot.Events.Server.COMMAND_REGISTER.register((dispatcher, context, selection) ->
                dispatcher.register(Commands.literal("jobsplus_test_arc")
                        .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                        .executes(command -> {
                            ServerPlayer player = command.getSource().getPlayerOrException();
                            IAction action = serializer.fromJson(TestMod.getId("completion"), GsonHelper.parse("""
                                    {
                                      "holder":{"type":"jobsplus:job","id":"jobsplus:miner"},
                                      "conditions":[{"type":"jobsplus:job_level","job":"jobsplus:miner","level":5}],
                                      "rewards":[
                                        {"type":"jobsplus:job_exp","min":1,"max":1},
                                        {"type":"jobsplus:job_exp","job":"jobsplus:miner","min":2,"max":2,"priority":3},
                                        {"type":"jobsplus:job_exp","job":"jobsplus:missing","min":4,"max":4},
                                        {"type":"jobsplus:job_exp","job":"jobsplus:farmer","min":8,"max":8},
                                        {"type":"jobsplus:job_coin","amount":7}
                                      ]
                                    }
                                    """));
                            RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), player.registryAccess());
                            try {
                                IActionSerializer.toNetwork(action, buf);
                                verify(player, IActionSerializer.fromNetwork(buf));
                                check(!buf.isReadable(), "trailing action bytes");
                            } finally {
                                buf.release();
                            }
                            command.getSource().sendSuccess(() -> TestMod.literal("Arc checks passed"), false);
                            return 1;
                        })));
    }

    private static void verify(ServerPlayer player, IAction action) {
        JobsServerPlayer jobs = (JobsServerPlayer) player;
        Job miner = jobs.jobsplus$getJob(Identifier.parse("jobsplus:miner"));
        double before = miner.getExperience();
        double coins = jobs.jobsplus$getCoins();
        ActionData data = new ActionDataBuilder((ArcPlayer) player, CompletionAction.TYPE).build();
        check(action.getConditions().getFirst().isMet(data), "level at threshold");
        check(action.getRewards().get(1).getPriority() == 3, "priority");
        action.getRewards().forEach(reward -> reward.apply(data));
        check(miner.getExperience() == before + 2 && jobs.jobsplus$getCoins() == coins + 7, "holderless rewards");
        JobInstance farmer = JobInstance.of(Identifier.parse("jobsplus:farmer"));
        check(farmer != null && jobs.jobsplus$getJob(farmer) == null, "unowned job");
        data.setSourceActionHolder(farmer);
        ((JobExpReward) action.getRewards().get(1)).apply(data);
        check(miner.getExperience() == before + 4, "explicit target overrides holder");

        JobInstance holder = miner.getJobInstance();
        holder.addAction(action);
        try {
            new ActionDataBuilder((ArcPlayer) player, CompletionAction.TYPE).build().sendToAction();
            check(miner.getExperience() == before + 7 && jobs.jobsplus$getCoins() == coins + 14,
                    "external trigger, holder fallback and missing targets");
        } finally {
            holder.removeAction(action);
        }
    }

    private static void check(boolean passed, String reason) {
        if (!passed) throw new IllegalStateException(reason);
    }
}
