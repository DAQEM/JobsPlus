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
