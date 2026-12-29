package com.daqem.jobsplus.client.gui.hud;

import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.client.gui.statusbar.JobsStatusBarsComponent;
import com.daqem.jobsplus.player.JobsPlayer;
import com.daqem.uilib.gui.hud.HudElement;
import net.minecraft.client.Minecraft;

import java.util.List;

/** Jobs+ entry point for the shared UILib editor. */
public class HudEditorScreen extends com.daqem.uilib.gui.hud.HudEditorScreen {
    public HudEditorScreen() {
        super(JobsPlus.API.translatable("gui.hud_editor.title"), elements());
    }

    private static List<HudElement> elements() {
        if (!(Minecraft.getInstance().player instanceof JobsPlayer player)) return List.of();
        JobsStatusBarsComponent bars = new JobsStatusBarsComponent(player);
        return bars.element().stream().toList();
    }
}
