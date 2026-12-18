package com.daqem.jobsplus.client.gui.jobs.widgets;

import com.daqem.jobsplus.JobsPlus;
import com.daqem.uilib.gui.widget.ScrollContainerWidget;
import com.daqem.uilib.util.GuiSprites;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.NotNull;
import net.minecraft.util.Mth;

public abstract class AbstractScrollWidget extends ScrollContainerWidget {

    private final static int SCROLL_HANDLE_WIDTH = 14;
    private final static int SCROLL_HANDLE_HEIGHT = 15;

    private final int itemHeight;

    public AbstractScrollWidget(int width, int height, int itemHeight) {
        super(width, height, 0);
        this.itemHeight = itemHeight;
    }

    @Override
    protected int scrollerHeight() {
        return SCROLL_HANDLE_HEIGHT;
    }

    @Override
    public boolean updateScrolling(double mouseX, double mouseY, int button) {
        this.scrolling = this.scrollable()
                && this.isValidClickButton(button)
                && mouseX >= this.scrollBarX()
                && mouseX <= this.scrollBarX() + SCROLL_HANDLE_WIDTH
                && mouseY >= this.getY()
                && mouseY < this.getBottom();
        return this.scrolling;
    }

    protected int scrollBarX() {
        return this.getRight() - SCROLL_HANDLE_WIDTH;
    }

    public int scrollBarY() {
        int availableHeight = this.height - this.scrollerHeight() - 8;
        int baseY = (int)(this.scrollAmount() * availableHeight / this.maxScrollAmount()) + this.getY() + 4;
        return Mth.clamp(baseY, this.getY() + 4, this.getBottom() - this.scrollerHeight() - 4);
    }

    @Override
    protected void extractScrollbar(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (this.scrollable()) {
            int scrollBarX = this.scrollBarX();
            int scrollerHeight = this.scrollerHeight();
            int scrollBarY = this.scrollBarY();
            GuiSprites.blit(
                    guiGraphics,
                    JobsPlus.API.getId("jobs/scroll_bar"),
                    scrollBarX + 3,
                    this.getY(),
                    8,
                    this.getHeight()
            );
            GuiSprites.blit(
                    guiGraphics,
                    JobsPlus.API.getId("jobs/scroll_handle"),
                    scrollBarX,
                    Mth.clamp(
                            scrollBarY,
                            this.getY() + 4,
                            this.getBottom() - scrollerHeight - 4
                    ),
                    14,
                    scrollerHeight
            );
        }
    }

    @Override
    protected double scrollRate() {
        return this.itemHeight;
    }
}
