package com.daqem.jobsplus;

import com.daqem.arc.api.action.IAction;
import com.daqem.arc.api.action.holder.IActionHolder;
import com.daqem.arc.api.action.holder.IActionHolderSerializer;
import com.daqem.arc.data.ActionManager;
import com.daqem.arc.registry.ArcRegistry;
import com.daqem.jobsplus.config.JobsPlusConfig;
import com.daqem.jobsplus.integration.arc.action.type.JobsPlusActionType;
import com.daqem.jobsplus.integration.arc.condition.type.JobsPlusConditionType;
import com.daqem.jobsplus.integration.arc.holder.holders.job.JobInstance;
import com.daqem.jobsplus.integration.arc.holder.holders.job.JobManager;
import com.daqem.jobsplus.integration.arc.holder.holders.powerup.PowerupInstance;
import com.daqem.jobsplus.integration.arc.holder.holders.powerup.PowerupManager;
import com.daqem.jobsplus.integration.arc.holder.type.JobsPlusActionHolderType;
import com.daqem.jobsplus.integration.arc.reward.type.JobsPlusRewardType;
import com.daqem.jobsplus.player.LeaderboardPlayer;
import com.daqem.jobsplus.player.ServerPlayerData;
import com.daqem.jobsplus.player.job.Job;
import com.daqem.jobsplus.player.job.powerup.Powerup;
import com.daqem.jobsplus.player.job.powerup.PowerupState;
import com.daqem.knot.api.platform.Platform;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.Dynamic;
import io.netty.buffer.Unpooled;
import net.minecraft.SharedConstants;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.util.profiling.InactiveProfiler;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Loads the data pack of Jobs+ the way the game does. The managers skip a file they can't parse with only an error in
 * the log, so every file has to be accounted for.
 */
class DatapackTest {

    private static final ResourceLocation MINER = new ResourceLocation("jobsplus", "miner");
    private static final ResourceLocation EFFICIENCY = new ResourceLocation("jobsplus", "miner/pickaxe_efficiency_i");
    private static Path data;

    @BeforeAll
    static void bootstrap() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        ArcRegistry.init();
        JobsPlusActionType.init();
        JobsPlusRewardType.init();
        JobsPlusConditionType.init();
        JobsPlusActionHolderType.init();
        // The loaders make a value available as soon as it is registered, Minecraft only does that when freezing
        Stream.of(ArcRegistry.ACTION, ArcRegistry.REWARD, ArcRegistry.CONDITION, ArcRegistry.ACTION_HOLDER, ArcRegistry.NUMBER_PROVIDER)
                .forEach(Registry::freeze);
        data = Path.of(Objects.requireNonNull(JobsPlus.class.getResource("/data/jobsplus/arc")).toURI()).getParent().getParent();
    }

    @BeforeEach
    void load() {
        reload(new JobManager());
        reload(new PowerupManager());
        reload(new ActionManager());
    }

    @AfterEach
    void reset() throws IOException {
        JobsPlusConfig.powerupPriceMultiplier.set(1.0);
        Files.deleteIfExists(configPowerup());
    }

    @Test
    void everyFileLoads() throws IOException {
        Set<String> jobs = files("jobsplus/jobsplus/jobs");
        Set<String> powerups = files("jobsplus/jobsplus/powerups");
        Set<String> actions = files("jobsplus/arc");
        assertFalse(jobs.isEmpty() || powerups.isEmpty() || actions.isEmpty());

        assertEquals(jobs, paths(JobManager.getInstance().getJobs().keySet().stream()));
        assertEquals(powerups, paths(PowerupManager.getInstance().getAllPowerups().keySet().stream()));
        // An action is only reachable through its holder, so this also finds holders that don't exist
        assertEquals(actions, paths(holders().stream().flatMap(holder -> holder.getActions().stream()).map(IAction::getIdentifier)));
    }

    @Test
    void powerupsBelongToAJobAndAParent() {
        for (PowerupInstance powerup : PowerupManager.getInstance().getAllPowerups().values()) {
            assertNotNull(JobInstance.of(powerup.getJobLocation()), () -> powerup.getIdentifier() + " has an unknown job");
            assertEquals(powerup.getParentLocation() == null, powerup.getParent() == null, () -> powerup.getIdentifier() + " has an unknown parent");
        }
    }

    /**
     * Some registries return a default for an unknown id, and an unknown tag is empty, without an error.
     */
    @Test
    void everyIdAndTagExists() throws IOException {
        Set<String> unknown = new TreeSet<>();
        for (Path file : jsonFiles(data)) {
            visitStrings(JsonParser.parseString(Files.readString(file)), value -> {
                if (value.startsWith("#") && value.contains(":")) {
                    ResourceLocation tag = new ResourceLocation(value.substring(1));
                    if (!tagExists("items", tag) && !tagExists("blocks", tag)) {
                        unknown.add(file.getFileName() + " " + value);
                    }
                } else if (value.startsWith("minecraft:")) {
                    ResourceLocation id = new ResourceLocation(value);
                    if (BuiltInRegistries.REGISTRY.stream().noneMatch(registry -> registry.containsKey(id))) {
                        unknown.add(file.getFileName() + " " + value);
                    }
                }
            });
        }
        assertEquals(Set.of(), unknown);
    }

    @Test
    void iconsKeepTheirPotionAndCount() {
        ItemStack icon = PowerupManager.getInstance().getAllPowerups().get(new ResourceLocation("jobsplus", "alchemist/harmful_potion_immunity_iv")).getIcon();
        assertTrue(ItemStack.matches(PotionUtils.setPotion(new ItemStack(Items.POTION, 4), Potions.POISON), icon));
    }

    /**
     * Without the power-ups for effects: Arc writes a field of effects that it only makes accessible in the game. Arc
     * tests those packets itself.
     */
    @Test
    void packetKeepsEveryJobAndPowerup() {
        List<IActionHolder> holders = holders().stream()
                .filter(holder -> holder.getActions().stream().noneMatch(action -> action.getType().getIdentifier().equals(new ResourceLocation("arc", "on_add_effect"))))
                .toList();
        assertTrue(holders.size() > 100);
        for (IActionHolder holder : holders) {
            IActionHolder decoded = roundTrip(holder);
            assertEquals(holder.getIdentifier(), decoded.getIdentifier());
            assertEquals(
                    holder.getActions().stream().map(IAction::getIdentifier).toList(),
                    decoded.getActions().stream().map(IAction::getIdentifier).toList()
            );
            if (holder instanceof PowerupInstance powerup) {
                assertTrue(ItemStack.matches(powerup.getIcon(), ((PowerupInstance) decoded).getIcon()));
            }
        }
    }

    @Test
    void packetDoesNotApplyThePriceMultiplierTwice() {
        PowerupInstance powerup = PowerupInstance.of(EFFICIENCY);
        int price = powerup.getPrice();
        assertTrue(price > 0);
        JobsPlusConfig.powerupPriceMultiplier.set(3.0);
        assertEquals(price * 3, powerup.getPrice());
        assertEquals(price * 3, ((PowerupInstance) roundTrip(powerup)).getPrice());
    }

    @Test
    void powerupsInTheConfigFolderUseTheNamespaceOfJobsPlus() throws IOException {
        Files.createDirectories(configPowerup().getParent());
        Files.copy(data.resolve("jobsplus/jobsplus/powerups/miner/pickaxe_efficiency_i.json"), configPowerup());
        reload(new PowerupManager());
        assertNotNull(PowerupInstance.of(new ResourceLocation("jobsplus", "from_config")));
    }

    @Test
    void playerDataKeepsTheToggles() {
        Job job = new Job(null, JobInstance.of(MINER), 7, 12.5, new ArrayList<>(List.of(new Powerup(EFFICIENCY, PowerupState.ACTIVE))));
        Tag tag = ServerPlayerData.CODEC.encodeStart(NbtOps.INSTANCE, new ServerPlayerData(List.of(job), 42.5, false, false)).result().orElseThrow();
        ServerPlayerData decoded = ServerPlayerData.CODEC.parse(NbtOps.INSTANCE, tag).result().orElseThrow();

        assertFalse(decoded.isExpEnabled());
        assertFalse(decoded.isCoinsEnabled());
        assertEquals(42.5, decoded.coins());
        assertEquals(MINER, decoded.jobs().get(0).getJobInstance().getIdentifier());
        assertEquals(7, decoded.jobs().get(0).getLevel());
        assertEquals(12.5, decoded.jobs().get(0).getExperience());
        Powerup powerup = decoded.jobs().get(0).getPowerupManager().getAllPowerups().get(0);
        assertEquals(EFFICIENCY, powerup.getPowerupInstance().getIdentifier());
        assertEquals(PowerupState.ACTIVE, powerup.getState());

        ((CompoundTag) tag).remove("exp_enabled");
        ((CompoundTag) tag).remove("coins_enabled");
        ServerPlayerData withoutToggles = ServerPlayerData.CODEC.parse(NbtOps.INSTANCE, tag).result().orElseThrow();
        assertTrue(withoutToggles.isExpEnabled());
        assertTrue(withoutToggles.isCoinsEnabled());
    }

    @Test
    void leaderboardPlayersAreSavedAndSent() {
        LeaderboardPlayer player = new LeaderboardPlayer(new UUID(1, 2), MINER, "Steve", 7, 12.5);
        player.setRank(3);
        assertEquals(player.toNbt(), LeaderboardPlayer.deserialize(new Dynamic<Tag>(NbtOps.INSTANCE, player.toNbt())).toNbt());

        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        LeaderboardPlayer.STREAM_CODEC.encode(buf, player);
        LeaderboardPlayer decoded = LeaderboardPlayer.STREAM_CODEC.decode(buf);
        assertEquals(0, buf.readableBytes());
        assertEquals(player.toNbt(), decoded.toNbt());
        assertEquals(3, decoded.getRank());
    }

    private static IActionHolder roundTrip(IActionHolder holder) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        IActionHolderSerializer.STREAM_CODEC.encode(buf, holder);
        IActionHolder decoded = IActionHolderSerializer.STREAM_CODEC.decode(buf);
        assertEquals(0, buf.readableBytes(), () -> holder.getIdentifier() + " has unread bytes");
        return decoded;
    }

    private static List<IActionHolder> holders() {
        return Stream.<IActionHolder>concat(
                JobManager.getInstance().getJobs().values().stream(),
                PowerupManager.getInstance().getAllPowerups().values().stream()
        ).toList();
    }

    private static void reload(PreparableReloadListener listener) {
        try (MultiPackResourceManager resourceManager = new MultiPackResourceManager(PackType.SERVER_DATA, List.of(new PathPackResources("test", data.getParent(), false)))) {
            listener.reload(CompletableFuture::completedFuture, resourceManager, InactiveProfiler.INSTANCE, InactiveProfiler.INSTANCE, Runnable::run, Runnable::run).join();
        }
    }

    private static Set<String> files(String folder) throws IOException {
        Path root = data.resolve(folder);
        Set<String> paths = new TreeSet<>();
        for (Path file : jsonFiles(root)) {
            String path = root.relativize(file).toString().replace('\\', '/');
            paths.add(path.substring(0, path.length() - ".json".length()));
        }
        return paths;
    }

    private static List<Path> jsonFiles(Path folder) throws IOException {
        try (Stream<Path> files = Files.walk(folder)) {
            return files.filter(file -> file.toString().endsWith(".json")).toList();
        }
    }

    private static Set<String> paths(Stream<ResourceLocation> locations) {
        Set<String> paths = new TreeSet<>();
        locations.map(ResourceLocation::getPath).forEach(paths::add);
        return paths;
    }

    private static boolean tagExists(String folder, ResourceLocation tag) {
        return DatapackTest.class.getResource("/data/" + tag.getNamespace() + "/tags/" + folder + "/" + tag.getPath() + ".json") != null;
    }

    /**
     * Skips the optional entries of tags, which are objects with an id that only exists on one of the loaders.
     */
    private static void visitStrings(JsonElement element, Consumer<String> visitor) {
        if (element instanceof JsonObject object) {
            if (object.has("required") && !object.get("required").getAsBoolean()) {
                return;
            }
            object.asMap().values().forEach(value -> visitStrings(value, visitor));
        } else if (element instanceof JsonArray array) {
            array.forEach(value -> visitStrings(value, visitor));
        } else if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
            visitor.accept(element.getAsString());
        }
    }

    private static Path configPowerup() {
        return Platform.INFO.getConfigFolder().resolve(JobsPlus.MOD_ID).resolve("powerups/from_config.json");
    }
}
