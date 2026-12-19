# Changelog

All notable changes to Jobs+ are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [2.0.1] - 2026-12-19

### Fixed
- Fixed dedicated-server login race where job and powerup packets decoded on the Netty IO thread before Arc synced job/powerup definitions (`#127`), by deferring resolution to the client thread and pushing player jobs on join.

## [2.0.0-PR1] - 2026-12-16

Minecraft 1.20.1. Snapshot build, published to `https://maven.daqem.com/snapshots` only.

### Added
- Added unit tests that load every job, power-up, and action of the data pack, check the items, tags, and other ids in it, send the jobs and power-ups through a packet, and save and load the data of players and the leaderboard.

### Changed
- Backported Jobs+ `9.2.0-PR2` and `testmod` from Minecraft 1.21.1 to Minecraft 1.20.1 across Fabric and Forge (Java 17, Fabric API `0.92.13+1.20.1`, Fabric Loader `0.20.1`, Forge `47.4.29`, Parchment `2023.09.03`, Fabric Loom `1.10.5`, ModDevGradle `2.0.150`, Gradle `8.14.9`). All jobs, power-ups, commands, screens, toasts, and the HUD editor of 9.2.0-PR2 are kept.
- Forge replaces NeoForge: `jobsplus-forge` takes the place of `jobsplus-neoforge`, and the `com.daqem.jobsplus.neoforge` package is now `com.daqem.jobsplus.forge`.
- Updated upstream DAQEM library dependencies to Knot `2.0.0-PR2`, UILib `2.0.0-PR1`, YAMLConfig `2.0.0-PR1`, Arc `2.0.0-PR1`, and Item Restrictions `2.0.0-PR1`.
- **Datapacks:** Minecraft 1.20.1 has no item components, so the `icon` of a job or power-up has a `tag` instead of `components`, such as `"tag": {"Potion": "minecraft:poison"}`. A `count` above the stack size of the item needs nothing else.
- **Datapacks:** Fabric and Forge have different common item tags on Minecraft 1.20.1. Jobs+ adds `#c:armors`, `#c:gems`, `#c:ingots`, `#c:tools`, and `#c:tools/bow` on both loaders. They contain the vanilla items, including the turtle helmet, and the items that other mods add to the matching `forge` tags.
- The Smith still gets no experience for smelting bricks and nether bricks, which Forge counts as ingots.
- **Breaking for addons:** packets and serializers use `FriendlyByteBuf` instead of `RegistryFriendlyByteBuf`, and the `StreamCodec` and `ByteBufCodecs` of Knot.

## [9.2.0-PR2] - 2026-12-15

Minecraft 1.21.1. Snapshot build, published to `https://maven.daqem.com/snapshots` only.

### Changed
- Updated upstream DAQEM library dependencies to Knot `9.2.0-PR2`, YAMLConfig `9.1.0-PR3`, Arc `9.2.0-PR3`, and Item Restrictions `9.1.0-PR2`.

### Fixed
- Fixed the Smith not gaining experience for crafting turtle helmets and modded armor, and the armor unbreaking power-ups having no effect on them. They used Arc's `#c:armor` item tag, which only lists the other vanilla armor, and now use the common `#c:armors` tag of Fabric and NeoForge.
- Fixed an error when running `/job set powerup` for a player that does not have the job. The command now says that the player does not have the job.
- Fixed the power-ups screen showing the wrong price on servers with a `powerup_price_multiplier` other than `1`, as the multiplier was applied twice.
- Fixed power-ups placed directly in `config/jobsplus/powerups` getting the `arc` namespace instead of `jobsplus`. Power-ups that refer to such a power-up as `arc:<name>` have to use `jobsplus:<name>` now.
- Fixed `/jobsplus toggleexp` and `/jobsplus togglecoins` being reset when the player rejoins or the server restarts.

## [9.2.0-PR1] - 2026-12-15

Minecraft 1.21.1. Snapshot build, published to `https://maven.daqem.com/snapshots` only.

### Added
- Added a `publish-snapshot.yml` workflow, which publishes `-PR` versions from the `1.21.1-snapshot` branch to the DAQEM snapshot Maven.

### Changed
- Backported Jobs+ `23.2.0` and `testmod` from Minecraft 26.4 to Minecraft 1.21.1 across Fabric and NeoForge (Java 21, Fabric API `0.116.19+1.21.1`, Fabric Loader `0.20.1`, NeoForge `21.1.268`, Parchment `2024.11.17`, Fabric Loom Remap `1.17.21`, Gradle `9.9.4`). All jobs, power-ups, commands, screens, toasts, and the HUD editor of 26.4 are kept.
- Updated upstream DAQEM library dependencies to Knot `9.2.0-PR1`, UILib `9.1.0-PR2`, YAMLConfig `9.1.0-PR2`, Arc `9.2.0-PR2`, and Item Restrictions `9.1.0-PR1`.
- Player data and the leaderboard are read and written as NBT compounds under the same `JobsPlus` and `JobsPlusLeaderboard` keys as on Minecraft 26.4.
- The leaderboard keeps track of players that left the server itself, so that their skin is still shown, as Minecraft 1.21.1 forgets them.
- **Breaking for addons:** `Identifier` is `ResourceLocation` on Minecraft 1.21.1. Jobs+'s own method names, such as `getIdentifier`, are unchanged.
- **Breaking for addons:** Minecraft 1.21.1 has no `ItemStackTemplate`, so the `JobInstance` and `PowerupInstance` constructors take an `ItemStack` as icon.
- **Breaking for addons:** `JobArgument`, `PowerupArgument`, and `EnumArgument` are Brigadier `ArgumentType`s again. `JobArgument.TYPE` and `PowerupArgument.TYPE` are `SingletonArgumentInfo`s, and `EnumArgument.TYPE` is replaced by `EnumArgument.Info`.
- **Breaking for addons:** Components and widgets take a `GuiGraphics`, and widgets draw in `renderWidget` with the mouse position and partial ticks. See the UILib `9.1.0` changelog.

### Removed
- Removed `JobInstance#getIconTemplate` and `PowerupInstance#getIconTemplate`. Use `getIconItem` and `getIcon`.
- The mouse cursor no longer changes over scroll bars, as Minecraft 1.21.1 has no cursor types.

## [23.2.0] - 2026-12-13

### Changed
- Ported Jobs+ and `testmod` from Minecraft 26.3 to Minecraft 26.4 across Fabric and NeoForge:
  - Updated dependencies to Fabric API `0.169.4+26.4`, NeoForge `26.4.0.31-beta`, and NeoForm `26.4-1`.
  - Updated DAQEM library dependencies to Knot `23.2.12`, UILib `23.1.0`, YAMLConfig `23.1.0`, ArcLib `23.2.0`, and ItemRestrictions `23.1.0`.
  - Updated build tooling to Fabric Loom `1.20.2` and Gradle `9.9.4`, which are required to set up Minecraft 26.4.
  - Updated `supported_minecraft_versions` to `26.4`, `rootProject.name` in `settings.gradle` to `JobsPlus 26.4`, the `mc-test` configuration, and GitHub Actions workflow branch triggers (`publish.yml` → `26.4`, `test.yml` → `26.4-dev`).
- Migrated `JobArgument`, `PowerupArgument`, and `EnumArgument` from the removed `ArgumentTypeInfo`/`SingletonArgumentInfo` and `SharedSuggestionProvider` to `SerializableArgument` and `SuggestionContext`, and registered their `SerializableArgument.Type`s on both loaders.
- Migrated `/job` and `/jobsplus` permission checks to `Commands.hasPermission(...)`, and numeric arguments to Minecraft's `IntegerArgument` and `DoubleArgument`, as Minecraft 26.4 rejects custom predicates and raw Brigadier argument types at startup.
- Migrated screens, widgets, and toasts to the new `GuiGraphicsExtractor`-only render methods, `GuiPipeline.TEXTURED`, and `isHighlighted()`.
- Updated `ServerLevelMixin` for the `Level` constructor's removed `isDebug` and `biomeZoomSeed` parameters.
- Updated `EventKeyPressed` for the new `KeyEvent` repeat flag and `JobsPlusSoundManager` for `Holder<SoundEvent>` UI sounds, and replaced the removed `Mth.clamp` with `Math.clamp`.

## [22.2.0] - 2026-12-13

### Changed
- Ported Jobs+ and `testmod` from Minecraft 26.2 to Minecraft 26.3 across Fabric and NeoForge:
  - Updated dependencies to Fabric API `0.169.0+26.3`, Fabric Loader `0.20.1`, NeoForge `26.3.0.119`, NeoForm `26.3-1`, and ModDevGradle `2.0.150`.
  - Updated DAQEM library dependencies to Knot `22.2.10`, UILib `22.1.1`, YAMLConfig `22.1.1`, ArcLib `22.2.0`, and ItemRestrictions `22.1.0`.
  - Updated `supported_minecraft_versions` to `26.3`, `rootProject.name` in `settings.gradle` to `JobsPlus 26.3`, and GitHub Actions workflow branch triggers (`publish.yml` → `26.3`, `test.yml` → `26.3-dev`).
- Migrated `JobsPlusClient.OPEN_MENU` key mapping away from removed `org.lwjgl.glfw.GLFW` and `InputConstants.Type.KEYSYM` to `InputConstants.Type.KEYBOARD` and `InputConstants.KEY_J`.
- Updated `PrimaryLevelDataMixin` constructor `@Inject` descriptor for Minecraft 26.3's new trailing `List<Integer> versionHistory` parameter (`Ljava/util/List;`).
- Hardened overloaded Mixin `@Inject` selectors with explicit JVM descriptors in `MixinServerPlayer` (`addAdditionalSaveData`, `readAdditionalSaveData`, `die`) and `MixinClientPacketListener` (`handleSystemChat`), and raised `jobsplus-common.mixins.json` `compatibilityLevel` to `JAVA_25`.

## [21.2.5] - 2026-10-12

### Fixed
- Fixed language file formatting issues.

## [21.2.4] - 2026-08-28

### Fixed
- Fixed exponential experience gain when modifying `experience_multiplier`.

## [21.2.3] - 2026-08-01

### Changed
- Simplified item condition height calculation in the Jobs UI.

## [21.2.2] - 2026-08-01

### Fixed
- Improved item validation by filtering by `ItemStack` instead of `Item`.

## [21.2.1] - 2026-07-31

### Changed
- Updated enchantment conditions to use `exp_cost`.

## [21.2.0] - 2026-07-28

### Changed
- Ported Jobs+ to Minecraft 26.2 and updated publishing workflows for Modrinth and CurseForge.

### Fixed
- Fixed player job data synchronization on death and dimension changes.

## [20.2.2] - 2026-06-15

### Fixed
- Fixed Turkish locale casing bug.

## [20.1.0] - 2026-04-10

### Added
- Scaled Hunter and Alchemist job rewards based on mob max health.
- Enhanced condition handling and job reward system.

### Changed
- Ported Jobs+ to Minecraft 26.1.1.

### Fixed
- Fixed item validation error and NeoForge build error.

## [19.1.0] - 2026-02-19

### Fixed
- Fixed sources JAR `archiveClassifier` naming.

## [19.0.9] - 2026-02-08

### Added
- Added till soil action to the Farmer job.

## [19.0.8] - 2026-02-05

### Added
- Added command to toggle coins earning.

### Changed
- Improved Gradle multi-loader build and publishing configuration.

## [19.0.7] - 2026-02-03

### Fixed
- Fixed experience display not showing after leveling up.

## [19.0.6] - 2026-02-02

### Changed
- Improved server-to-client synchronization.

## [19.0.5] - 2026-01-26

### Added
- Added translations for the 5 most common languages.

### Fixed
- Fixed mining speed desynchronization.

## [19.0.4] - 2026-01-22

### Fixed
- Fixed leaderboard entries remaining after deleting a playerdata file.
- Fixed error when saving power-up data.

## [19.0.3] - 2026-01-22

### Added
- Added admin command to disable experience gaining.

### Fixed
- Fixed error when saving power-up data.

## [19.0.2] - 2026-01-12

### Fixed
- Fixed players not receiving experience after death.
- Fixed Hunter attack speed multiplier.

## [19.0.0] - 2025-11-19

### Added
- Added player profiles, job leaderboards, HUD editor command, custom config `lang` folder, `required job exp` config option, and toggle button tooltips.

### Changed
- Ported Jobs+ to Minecraft 1.21.11 and improved jobs/power-up config loading.

### Fixed
- Fixed client-side condition evaluation, ItemRestrictions compatibility, and redundant client power-up storage.

## [1.6.2-1.21.9] - 2025-10-03

### Changed
- Ported Jobs+ to Minecraft 1.21.9.

### Fixed
- Fixed server crash, item tags in power-ups, and `shovel_efficiency_ii` power-up.

## [1.6.0-1.21.6] - 2025-09-14

### Changed
- Ported Jobs+ to Minecraft 1.21.6.

## [1.5.4-1.21.5] - 2025-03-28

### Changed
- Ported Jobs+ to Minecraft 1.21.5.

## [1.5.0-1.21.1] - 2025-02-25

### Added
- Added level-up and item-unlock toasts.

### Changed
- Ported Jobs+ to Minecraft 1.21 / 1.21.1 and migrated configuration to YAMLConfig.

### Fixed
- Fixed duplication glitch, jobs screen client/server sync, ItemRestrictions level sorting, power-up purchasing, server startup crash, and `NullPointerException` / `ClassNotFoundException` issues.

## [1.3.7] - 2024-03-24

### Changed
- Updated integration for the new ArcLib release.

## [1.3.6] - 2024-03-10

### Fixed
- Fixed `JobLevelCondition` evaluation.

## [1.3.5] - 2024-03-10

### Fixed
- Fixed coins and chat formatting issues.

## [1.3.4] - 2024-03-05

### Added
- Added `HasPowerupActivatedCondition` and GUI screen translations.

### Fixed
- Fixed startup crash, level-up translation handling, Lumberjack stone-mining EXP bug, Job EXP multiplier reward, and Job EXP visual glitch.

## [1.0.0] - 2023-10-22

### Added
- Initial Jobs+ Remastered release for Minecraft 1.19.2 and 1.20.1 with 10 jobs, power-ups, Jobs & Power-ups screens, ArcLib integration, and ItemRestrictions integration.
