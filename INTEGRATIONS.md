# Jobs+ integrations on Minecraft 26.4

## Arc actions and rewards

Arc is the only bridge required. For example, with Questlines installed, put an action like this in `data/example/arc/quest_bonus.json` to reward miners on quest completion.

```json
{
  "type": "questlines:on_quest_complete",
  "holder": {"type": "jobsplus:job", "id": "jobsplus:miner"},
  "conditions": [{"type": "jobsplus:job_level", "job": "jobsplus:miner", "level": 5}],
  "rewards": [
    {"type": "jobsplus:job_exp", "min": 10, "max": 10},
    {"type": "jobsplus:job_coin", "amount": 5}
  ]
}
```

For a reward owned by a quest or another non-job holder, specify the target explicitly.

```json
{"type": "jobsplus:job_exp", "job": "jobsplus:miner", "min": 10, "max": 15}
```

The optional `job` takes precedence over any source holder. Missing definitions and jobs the player does not own give no XP and never fall back to another job. Without `job`, only a job holder supplies a target. Both bounds accept Arc number providers and default to zero. Set both for a fixed amount. XP goes through normal Jobs+ multipliers, toggles and level events.

Java integrations can use `new JobExpReward(chance, priority, min, max, jobId)`. The original four-argument constructor still uses the holder. `getJobLocation()` returns null for that case. The packet adds a nullable identifier after the bounds, so update clients and servers together.

## Arc definitions and previews

Every Jobs+ type implements `define`, so `ArcCodecs.definitions(resourceId)` lists them with `supportsEncoding()` set and `ArcCodecs.condition/reward/action` can decode and re-encode them. The fields are:

| Type | Fields |
|---|---|
| `jobsplus:job_exp` (reward) | `min`, `max` (number providers, default 0), `job` (optional, derived from the source job holder) |
| `jobsplus:job_coin` (reward) | `amount` (required) |
| `jobsplus:job_exp_multiplier` (reward) | `job`, `multiplier` (required) |
| `jobsplus:has_job` (condition) | `job` (required) |
| `jobsplus:job_level` (condition) | `job` (optional, derived from the source job holder), `level` (number provider, default 0) |
| `jobsplus:job_experience_percentage` (condition) | `percentage` (0 to 100, uses the source job holder) |
| `jobsplus:has_powerup_activated`, `jobsplus:powerup_not_active` (conditions) | `powerup` (required) |
| `jobsplus:on_job_exp`, `jobsplus:on_job_level_up` (actions) | Arc's standard action fields only |

Labels use `jobsplus.<kind>.<path>` and `jobsplus.arc.field.<name>`. Job and powerup IDs are plain `IDENTIFIER` fields without a `registry()` picker, because Jobs+ loads them from data packs rather than a Minecraft registry. An editor can list `JobManager.getInstance().getJobs()` and `PowerupManager.getInstance().getAllPowerups()` for suggestions.

`condition.describe()` and `getIcon()` return the job or powerup icon as a fresh stack. If the definition is missing they return an empty stack and the ID as the name. Jobs+ conditions are read-only and work with `ConditionEvaluator`. Holder-relative conditions such as `job_experience_percentage` fail rather than report missing data when the preview has no job holder, so set the source holder on the preview context.

## HUD editor

`/jobsplus hud` opens `com.daqem.jobsplus.client.gui.hud.HudEditorScreen`, which extends UILib's `com.daqem.uilib.gui.hud.HudEditorScreen`. Jobs+ registers one `HudElement`, the job status bars, which is built from `JobsStatusBarsComponent.element()`. The gameplay HUD draws the same element, so the preview and the game use the same size and position.

Jobs+ needs the following from the shared editor:

- Settings stay in `jobsplus-client.yaml` under `status_bar` (`horizontal_alignment`, `vertical_alignment`, `x_offset`, `y_offset`, plus `scale`, `opacity` and `visible`). `StatusBarPlacement` converts them to `HudPlacement`. Jobs+ bottom offsets historically include an extra pixel, so the editor shows a bottom offset one higher than the stored value. Right and bottom offsets count inward in both systems.
- The element exists only when at least one selected job is owned. Otherwise the command reports that a job must be selected first, as before.
- Saving happens through UILib's commit callback when a move ends or the editor closes. The Jobs+ HUD is not drawn while the editor is open, so the preview is not duplicated.
- The editor's instructions come from UILib. The old `jobsplus.gui.hud_editor.instructions` key is no longer used.
