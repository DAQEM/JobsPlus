package com.daqem.jobsplus.client.gui.jobs.widgets;

import org.jetbrains.annotations.NotNull;
import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.client.gui.GuiTooltips;
import com.daqem.jobsplus.client.gui.jobs.JobsScreenState;
import com.daqem.jobsplus.config.JobsPlusClientConfig;
import com.daqem.jobsplus.integration.arc.holder.holders.job.JobInstance;
import com.daqem.uilib.gui.widget.CustomButtonWidget;
import com.daqem.uilib.util.GuiSprites;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

import java.util.ArrayList;
import java.util.List;

public class ToggleJobStatusBarWidget extends CustomButtonWidget {

    private final static Component MESSAGE = JobsPlus.API.translatable("gui.jobs.toggle_job_status_bar");
    private static final WidgetSprites SPRITES = new WidgetSprites(
            JobsPlus.API.getId("jobs/job_status_bar_toggle"),
            JobsPlus.API.getId("jobs/job_status_bar_toggle_active")
    );

    private final JobsScreenState state;

    public ToggleJobStatusBarWidget(JobsScreenState state) {
        super(107, 0, 7, 7, MESSAGE, null, button -> {
            List<String> jobs = new ArrayList<>(JobsPlusClientConfig.jobStatusBarJobs.get());
            String jobLocation = state.getSelectedJob().getJobInstance().getIdentifier().toString();
            if (jobs.contains(jobLocation)) {
                jobs.remove(jobLocation);
            } else {
                jobs.add(jobLocation);
            }
            JobsPlusClientConfig.jobStatusBarJobs.set(jobs);
            JobsPlusClientConfig.config.save();
        });
        this.state = state;
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        List<String> jobs = JobsPlusClientConfig.jobStatusBarJobs.get();
        JobInstance jobInstance = state.getSelectedJob().getJobInstance();
        String jobLocation = jobInstance.getIdentifier().toString();
        boolean active = jobs.contains(jobLocation);
        GuiSprites.blit(guiGraphics, SPRITES.get(true, active || this.isHovered()), this.getX(), this.getY(), this.getWidth(), this.getHeight(), this.alpha);
        guiGraphics.hLine(this.getX() + 2, this.getX() + 4, this.getY() + 3, 0xFF000000 | jobInstance.getColorDecimal());

        if (this.isHovered()) {
            if (active) {
                GuiTooltips.setForNextRenderPass(List.of(
                        JobsPlus.API.translatable("gui.jobs.job_status_bar.toggle.enabled").setStyle(Style.EMPTY.withBold(true).withColor(jobInstance.getColorDecimal())),
                        JobsPlus.API.translatable("gui.jobs.job_status_bar.toggle.command")
                ));
            } else {
                GuiTooltips.setForNextRenderPass(List.of(
                        JobsPlus.API.translatable("gui.jobs.job_status_bar.toggle.disabled").setStyle(Style.EMPTY.withBold(true).withColor(jobInstance.getColorDecimal())),
                        JobsPlus.API.translatable("gui.jobs.job_status_bar.toggle.command")
                ));
            }
        }
    }
}
