package com.daqem.jobsplus.client.gui.jobs.widgets;

import org.jetbrains.annotations.NotNull;
import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.client.gui.jobs.JobsScreenState;
import com.daqem.jobsplus.client.gui.powerups.PowerupsScreen;
import com.daqem.jobsplus.client.gui.powerups.PowerupsScreenState;
import com.daqem.uilib.gui.widget.CustomButtonWidget;
import com.daqem.uilib.util.GuiSprites;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class PowerupsButtonWidget extends CustomButtonWidget {

    private final static Component MESSAGE = JobsPlus.API.translatable("gui.jobs.powerups");

    private final JobsScreenState state;

    public PowerupsButtonWidget(JobsScreenState state) {
        super(186, 188, Minecraft.getInstance().font.width(MESSAGE) + 20, 18, MESSAGE, null,
                button -> Minecraft.getInstance().setScreen(new PowerupsScreen(new PowerupsScreenState(
                        state.getSelectedJob(),
                        state.getCoins()
                ), Minecraft.getInstance().screen))
        );
        this.state = state;
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        GuiSprites.blit(guiGraphics, JobsPlus.API.getId("jobs/tab_bottom"), this.getX(), this.getY(), this.getWidth(), this.getHeight(), this.alpha);
        guiGraphics.drawString(
                Minecraft.getInstance().font,
                this.getMessage(),
                this.getX() + 10,
                this.getY() + 6,
                (isHoveredOrFocused() ? this.state.getSelectedJob().getJobInstance().getColorDecimal() : 0x1E1410) | Mth.ceil(this.alpha * 255.0F) << 24,
                false
        );
    }
}
