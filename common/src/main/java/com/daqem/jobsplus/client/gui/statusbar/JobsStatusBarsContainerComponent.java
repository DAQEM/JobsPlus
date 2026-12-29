package com.daqem.jobsplus.client.gui.statusbar;

import com.daqem.jobsplus.player.JobsPlayer;
import com.daqem.uilib.gui.component.EmptyComponent;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class JobsStatusBarsContainerComponent extends EmptyComponent {

    private JobsPlayer cachedJobsPlayer;
    private JobsStatusBarsComponent bars;

    public JobsStatusBarsContainerComponent() {
        super(0, 0, 0, 0);
    }

    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, JobsPlayer jobsPlayer) {
        if (cachedJobsPlayer != jobsPlayer) {
            cachedJobsPlayer = jobsPlayer;
            bars = new JobsStatusBarsComponent(jobsPlayer);
        }
        bars.element().ifPresent(element ->
                element.draw(graphics, graphics.guiWidth(), graphics.guiHeight(), element.placement()));
    }
}
