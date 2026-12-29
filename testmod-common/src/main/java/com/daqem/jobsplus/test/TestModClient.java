package com.daqem.jobsplus.test;

import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.config.JobsPlusClientConfig;
import com.daqem.jobsplus.player.JobsPlayer;
import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.EventsService;
import com.daqem.uilib.gui.component.text.TextComponent;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;

import java.util.List;

public class TestModClient {

    public static void init() {
        // Seed an existing HUD selection for the mc-test editor scenario.
        EventsService.Client.RAW_INPUT_KEY_PRESSED.register((client, key, scan, action, modifiers) -> {
            if (key == InputConstants.KEY_F8 && action == InputConstants.PRESS) {
                JobsPlusClientConfig.jobStatusBarJobs.set(List.of("jobsplus:miner"));
            }
            return EventResult.PASS;
        });
        EventsService.Client.HUD_RENDER.register((graphics, _) -> {
            if (Minecraft.getInstance().player instanceof JobsPlayer jobsPlayer) {
                TextComponent debugText = new TextComponent(
                        0, 0, JobsPlus.API.literal("Jobs: " + jobsPlayer.jobsplus$getJobs().size() + ", Power-ups: " + jobsPlayer.jobsplus$getJobs().stream().mapToLong(job -> job.getPowerupManager().getAllActivePowerups().size()).sum() + "/" + jobsPlayer.jobsplus$getJobs().stream().mapToLong(job -> job.getPowerupManager().getAllPowerups().size()).sum())
                );
                debugText.extractRenderState(graphics);
            }
        });
    }
}
