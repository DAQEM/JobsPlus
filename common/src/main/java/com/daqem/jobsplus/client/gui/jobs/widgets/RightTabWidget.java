package com.daqem.jobsplus.client.gui.jobs.widgets;

import org.jetbrains.annotations.NotNull;
import com.daqem.jobsplus.client.gui.jobs.JobsScreenState;
import com.daqem.jobsplus.client.gui.jobs.tab.RightTab;
import com.daqem.uilib.gui.widget.CustomButtonWidget;
import com.daqem.uilib.util.GuiSprites;
import net.minecraft.client.gui.GuiGraphics;

public class RightTabWidget extends CustomButtonWidget {

    private final JobsScreenState state;
    private final RightTab tab;

    public RightTabWidget(JobsScreenState state, RightTab tab) {
        super(0, 0, 30, 22, tab.getName(), null, button -> state.setSelectedRightTab(tab));
        this.state = state;
        this.tab = tab;
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        GuiSprites.blit(
                guiGraphics,
                this.state.getSelectedRightTab() == this.tab ? tab.getActiveSprite() : tab.getInactiveSprite(),
                this.getX(),
                this.getY(),
                this.getWidth(),
                this.getHeight()
        );
    }
}
