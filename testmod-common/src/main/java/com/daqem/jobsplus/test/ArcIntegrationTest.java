package com.daqem.jobsplus.test;

import com.daqem.arc.api.action.IAction;
import com.daqem.arc.api.action.IActionSerializer;
import com.daqem.arc.api.action.data.ActionDataBuilder;
import com.daqem.arc.api.condition.ConditionEvaluator;
import com.daqem.arc.api.condition.ICondition;
import com.daqem.arc.api.definition.ArcCodecs;
import com.daqem.arc.api.definition.ArcDefinition;
import com.daqem.arc.api.definition.ArcField;
import com.daqem.arc.api.player.ArcPlayer;
import com.daqem.arc.data.ActionData;
import com.daqem.jobsplus.integration.arc.holder.holders.job.JobInstance;
import com.daqem.jobsplus.integration.arc.reward.rewards.job.JobExpReward;
import com.daqem.jobsplus.player.JobsServerPlayer;
import com.daqem.jobsplus.player.job.Job;
import com.daqem.knot.Knot;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import io.netty.buffer.Unpooled;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;

import java.util.ArrayList;
import java.util.List;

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
                                verifyDefinitions(player);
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

    private static final List<String> CONDITIONS = List.of(
            "{\"type\":\"jobsplus:has_job\",\"job\":\"jobsplus:miner\"}",
            "{\"type\":\"jobsplus:job_level\",\"job\":\"jobsplus:miner\",\"level\":5}",
            "{\"type\":\"jobsplus:job_level\",\"level\":{\"type\":\"arc:constant\",\"value\":2}}",
            "{\"type\":\"jobsplus:job_experience_percentage\",\"percentage\":50,\"inverted\":true}",
            "{\"type\":\"jobsplus:powerup_not_active\",\"powerup\":\"jobsplus:miner/pickaxe_efficiency_i\"}",
            "{\"type\":\"jobsplus:has_powerup_activated\",\"powerup\":\"jobsplus:miner/pickaxe_efficiency_i\"}");
    private static final List<String> REWARDS = List.of(
            "{\"type\":\"jobsplus:job_exp\",\"min\":1,\"max\":3}",
            "{\"type\":\"jobsplus:job_exp\",\"job\":\"jobsplus:miner\",\"min\":2,\"chance\":50}",
            "{\"type\":\"jobsplus:job_coin\",\"amount\":7,\"priority\":3}",
            "{\"type\":\"jobsplus:job_exp_multiplier\",\"job\":\"jobsplus:miner\",\"multiplier\":1.5}");

    /** Codecs, editor metadata, icons and diagnostic previews for every Jobs+ Arc type. */
    private static void verifyDefinitions(ServerPlayer player) {
        Identifier id = TestMod.getId("definitions");
        var ops = player.registryAccess().createSerializationContext(JsonOps.INSTANCE);
        var definitions = ArcCodecs.definitions(id).stream()
                .filter(d -> d.id().getNamespace().equals("jobsplus")).toList();
        check(definitions.size() == 10, "definition count " + definitions.size());
        for (var definition : definitions) {
            check(definition.supportsEncoding(), "encodable " + definition.id());
        }
        var jobExp = definitions.stream().filter(d -> d.id().getPath().equals("job_exp")
                && d.kind() == ArcDefinition.Kind.REWARD).findFirst().orElseThrow();
        var job = jobExp.fields().stream().filter(f -> f.name().equals("job")).findFirst().orElseThrow();
        check(!job.required() && job.defaultFrom() != null && job.type() == ArcField.Type.IDENTIFIER, "job field");

        List<ICondition> conditions = new ArrayList<>();
        for (String json : CONDITIONS) conditions.add(roundTrip(ArcCodecs.condition(id), ops, json));
        for (String json : REWARDS) roundTrip(ArcCodecs.reward(id), ops, json);
        roundTrip(ArcCodecs.action(id), ops, """
                {"type":"jobsplus:on_job_exp","holder":{"type":"jobsplus:job","id":"jobsplus:miner"},
                 "rewards":[{"type":"jobsplus:job_coin","amount":1}]}""");

        check(!conditions.getFirst().describe().icon().isEmpty(), "job icon");
        check(!conditions.get(4).getIcon().isEmpty(), "powerup icon");
        check(conditions.get(2).getIcon().isEmpty(), "holder-relative level has no fixed icon");
        var preview = ConditionEvaluator.evaluate((ArcPlayer) player, conditions.subList(0, 2));
        check(preview.passed(), "owned miner preview");
        var missing = ConditionEvaluator.check(new ActionDataBuilder((ArcPlayer) player, CompletionAction.TYPE).build(),
                roundTrip(ArcCodecs.condition(id), ops, "{\"type\":\"jobsplus:has_job\",\"job\":\"jobsplus:missing\"}"));
        check(missing.status() == ConditionEvaluator.Status.FAIL, "missing job preview");
    }

    /** Decodes, encodes and decodes again; both encodings must match and keep explicit targets. */
    private static <T> T roundTrip(Codec<T> codec, DynamicOps<JsonElement> ops, String json) {
        T value = codec.parse(ops, GsonHelper.parse(json)).getOrThrow();
        JsonElement encoded = codec.encodeStart(ops, value).getOrThrow();
        JsonElement again = codec.encodeStart(ops, codec.parse(ops, encoded).getOrThrow()).getOrThrow();
        check(encoded.equals(again), "stable encoding " + encoded);
        JsonObject source = GsonHelper.parse(json);
        for (String key : List.of("job", "powerup", "percentage", "multiplier", "amount")) {
            if (source.has(key)) check(source.get(key).equals(encoded.getAsJsonObject().get(key)), key + " in " + encoded);
        }
        return value;
    }

    private static void check(boolean passed, String reason) {
        if (!passed) throw new IllegalStateException(reason);
    }
}
