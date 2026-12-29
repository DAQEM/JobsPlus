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

## HUD editor

`/jobsplus hud` opens `com.daqem.jobsplus.client.gui.hud.HudEditorScreen`, which extends UILib's `com.daqem.uilib.gui.hud.HudEditorScreen`. Jobs+ registers one `HudElement`, the job status bars, which is built from `JobsStatusBarsComponent.element()`. The gameplay HUD draws the same element, so the preview and the game use the same size and position.

Jobs+ needs the following from the shared editor:

- Settings stay in `jobsplus-client.yaml` under `status_bar` (`horizontal_alignment`, `vertical_alignment`, `x_offset`, `y_offset`, plus `scale`, `opacity` and `visible`). `StatusBarPlacement` converts them to `HudPlacement`. Jobs+ bottom offsets historically include an extra pixel, so the editor shows a bottom offset one higher than the stored value. Right and bottom offsets count inward in both systems.
- The element exists only when at least one selected job is owned. Otherwise the command reports that a job must be selected first, as before.
- Saving happens through UILib's commit callback when a move ends or the editor closes. The Jobs+ HUD is not drawn while the editor is open, so the preview is not duplicated.
- The editor's instructions come from UILib. The old `jobsplus.gui.hud_editor.instructions` key is no longer used.
