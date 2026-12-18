package com.daqem.jobsplus.client.gui.jobs.widgets;

import org.jetbrains.annotations.NotNull;
import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.client.gui.confimation.ConfirmationScreen;
import com.daqem.jobsplus.client.gui.confimation.ConfirmationScreenState;
import com.daqem.jobsplus.client.gui.jobs.JobsScreenState;
import com.daqem.jobsplus.config.JobsPlusConfig;
import com.daqem.jobsplus.integration.arc.holder.holders.job.JobInstance;
import com.daqem.jobsplus.networking.c2s.ServerboundOpenJobsScreenPacket;
import com.daqem.jobsplus.networking.c2s.ServerboundStartJobPacket;
import com.daqem.jobsplus.player.job.Job;
import com.daqem.knot.Knot;
import com.daqem.uilib.gui.widget.CustomButtonWidget;
import com.daqem.uilib.util.GuiSprites;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class StartJobButtonWidget extends CustomButtonWidget {

    private final static Component MESSAGE = JobsPlus.API.translatable("gui.jobs.start_job");

    private final JobsScreenState state;

    public StartJobButtonWidget(JobsScreenState state) {
        super(26, 168, Minecraft.getInstance().font.width(MESSAGE) + 20, 18, MESSAGE, null, button -> {
            Job selectedJob = state.getSelectedJob();
            JobInstance jobInstance = selectedJob.getJobInstance();
            int jobAmount = state.getJobs().stream().filter(job -> job.getLevel() > 0).toList().size();
            Component freeJobMessage = JobsPlus.API.translatable("gui.confirmation.purchase_job.free", jobInstance.getName());
            Component paidJobMessage = JobsPlus.API.translatable("gui.confirmation.purchase_job.paid", jobInstance.getName(), jobInstance.getPrice());
            if (selectedJob.getLevel() == 0) {
                Minecraft.getInstance().setScreen(new ConfirmationScreen(Minecraft.getInstance().screen, new ConfirmationScreenState(
                        jobAmount >= JobsPlusConfig.amountOfFreeJobs.get() ? paidJobMessage : freeJobMessage,
                        () -> {
                            Knot.NETWORKING.sendToServer(new ServerboundStartJobPacket(selectedJob.getJobInstance().getIdentifier()));
                            Knot.NETWORKING.sendToServer(new ServerboundOpenJobsScreenPacket());
                        }
                )));
            }
        });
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
