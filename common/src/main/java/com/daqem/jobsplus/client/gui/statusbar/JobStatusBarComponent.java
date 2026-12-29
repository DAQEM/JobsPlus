package com.daqem.jobsplus.client.gui.statusbar;

import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.config.JobsPlusClientConfig;
import com.daqem.jobsplus.player.job.Job;
import com.daqem.uilib.gui.component.AbstractComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;

public class JobStatusBarComponent extends AbstractComponent {

    private final Job job;
    private float opacity = 1;

    public JobStatusBarComponent(Job job) {
        super(0, 0, 0, 0);
        this.job = job;
    }

    boolean represents(Job current) {
        return job == current;
    }

    void measure() {
        setWidth(JobsPlusClientConfig.jobStatusBarWidth.get() - 1);
        setHeight(3 + (JobsPlusClientConfig.jobStatusBarDetailed.get() ? Minecraft.getInstance().font.lineHeight : 0));
    }

    void setOpacity(float opacity) {
        this.opacity = opacity;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick, int parentWidth, int parentHeight) {
        boolean isDetailed = JobsPlusClientConfig.jobStatusBarDetailed.get();
        int lineHeight = Minecraft.getInstance().font.lineHeight;
        int color = ARGB.multiplyAlpha(JobsPlusClientConfig.jobStatusBarColor.get().intValue(), opacity);
        int empty = ARGB.multiplyAlpha(JobsPlusClientConfig.jobStatusBarEmptyColor.get().intValue(), opacity);
        int jobColor = ARGB.color(opacity, job.getJobInstance().getColorDecimal());
        int yOffset = isDetailed ? lineHeight : 0;
        guiGraphics.horizontalLine(getTotalX() + 1, getTotalX() + getWidth() - 1, getTotalY() + yOffset, color);
        guiGraphics.horizontalLine(getTotalX(), getTotalX() + getWidth(), getTotalY() + 1 + yOffset, color);
        guiGraphics.horizontalLine(getTotalX() + 1, getTotalX() + getWidth() - 1, getTotalY() + 1 + yOffset, empty);
        guiGraphics.horizontalLine(getTotalX() + 1, getTotalX() + getWidth() - 1, getTotalY() + 2 + yOffset, color);

        double experiencePercentage = job.getExperiencePercentage();
        if ( experiencePercentage > 0) {
            guiGraphics.horizontalLine(getTotalX() + 1, getTotalX() + (int) (getWidth() * (experiencePercentage / 100.0f)) - 1, getTotalY() + 1 + yOffset, jobColor);
        }

        if (isDetailed) {
            Font font = Minecraft.getInstance().font;
            String jobName = job.getJobInstance().getName().getString();
            String suffix = " " + job.getLevel() + " (" + JobsPlus.formatExp(experiencePercentage) + "%)";

            // Start with full text
            String text = jobName + suffix;

            // Check if text is too wide
            if (font.width(text) > getWidth()) {
                String ellipsis = "...";
                int suffixWidth = font.width(suffix);
                int ellipsisWidth = font.width(ellipsis);

                // Calculate how much space is left for the name after reserving space for suffix and ellipsis
                int availableNameWidth = getWidth() - suffixWidth - ellipsisWidth;

                if (availableNameWidth > 0) {
                    // Truncate name based on visual width
                    String truncatedName = font.plainSubstrByWidth(jobName, availableNameWidth);
                    text = truncatedName + ellipsis + suffix;
                } else {
                    // Fallback if space is extremely tight
                    text = suffix;
                }
            }

            guiGraphics.text(
                    font,
                    text,
                    getTotalX(),
                    getTotalY(),
                    jobColor,
                    false
            );
        }
    }

    public int getJobLevel() {
        return job.getLevel();
    }
}