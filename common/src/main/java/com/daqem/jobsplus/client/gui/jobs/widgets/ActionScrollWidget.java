package com.daqem.jobsplus.client.gui.jobs.widgets;

import org.jetbrains.annotations.NotNull;
import com.daqem.uilib.api.component.IComponent;
import net.minecraft.client.gui.GuiGraphics;

public class ActionScrollWidget extends AbstractScrollWidget {

    // Items are drawn at z 150 and their decorations at z 200, the fade has to cover both
    private static final int FADE_Z = 250;

    public ActionScrollWidget(int width, int height) {
        super(width, height, 8);
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
        if (!getComponents().isEmpty()) {
            IComponent firstComponent = getComponents().getFirst();
            if (firstComponent.getHeight() > getHeight() && scrollAmount() < maxScrollAmount()) {
                guiGraphics.fillGradient(
                        this.getX(), this.getY() + getHeight() - 8, this.getX() + firstComponent.getWidth(), this.getY() + this.getHeight(),
                        FADE_Z, 0x00D8BF96, 0xFFD8BF96
                );
            }
            if (firstComponent.getHeight() > getHeight() && scrollAmount() > 0) {
                guiGraphics.fillGradient(
                        this.getX(), this.getY(), this.getX() + firstComponent.getWidth(), this.getY() + 8,
                        FADE_Z, 0xFFD8BF96, 0x00D8BF96
                );
            }
        }
    }
}
