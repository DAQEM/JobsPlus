package com.daqem.jobsplus.client.gui.jobs.components;

import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.client.gui.jobs.JobsScreenState;
import com.daqem.jobsplus.client.gui.jobs.widgets.StartJobButtonWidget;
import com.daqem.jobsplus.client.gui.jobs.widgets.ToggleJobStatusBarWidget;
import com.daqem.jobsplus.config.JobsPlusConfig;
import com.daqem.jobsplus.integration.arc.holder.holders.job.JobInstance;
import com.daqem.jobsplus.player.job.Job;
import com.daqem.uilib.gui.component.EmptyComponent;
import com.daqem.uilib.gui.component.item.ItemComponent;
import com.daqem.uilib.gui.component.sprite.SpriteComponent;
import com.daqem.uilib.gui.component.text.TruncatedTextComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;

public class SelectedJobComponent extends EmptyComponent {

    private final JobsScreenState state;
    private final TruncatedTextComponent jobTitleComponent;
    private final ItemComponent jobIconComponent;
    private final StartJobButtonWidget startJobButtonWidget;
    private final ToggleJobStatusBarWidget toggleJobStatusBarWidget;

    public SelectedJobComponent(JobsScreenState state) {
        super(21, 20, 117, 34);
        this.state = state;
        this.jobTitleComponent = new TruncatedTextComponent(26, 0, 90, Component.empty(), 0);
        this.jobIconComponent = new ItemComponent(4, 4, ItemStack.EMPTY);
        this.startJobButtonWidget = new StartJobButtonWidget(this.state);
        this.toggleJobStatusBarWidget = new ToggleJobStatusBarWidget(this.state);

        SpriteComponent jobIconSlotComponent = new SpriteComponent(0, 0, 24, 24, JobsPlus.API.getId("jobs/job_icon_slot"));
        SpriteComponent separatorComponent = new SpriteComponent(0, 27, 113, 7, JobsPlus.API.getId("jobs/separator_line"));

        this.addComponent(this.jobTitleComponent);
        this.addComponent(jobIconSlotComponent);
        this.addComponent(separatorComponent);
        this.addComponent(this.jobIconComponent);
        if (this.state.getSelectedJob().getLevel() == 0 && canStartNewJob()) {
            this.addWidget(this.startJobButtonWidget);
        }
        if (this.state.getSelectedJob().getLevel() > 0) {
            this.addWidget(this.toggleJobStatusBarWidget);
        }
    }

    @Override
    public void extractRenderState(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, int parentWidth, int parentHeight) {
        Job selectedJob = this.state.getSelectedJob();
        JobInstance jobInstance = selectedJob.getJobInstance();

        this.jobTitleComponent.setText(jobInstance.getName().copy().withStyle(Style.EMPTY.withBold(true)));
        this.jobTitleComponent.setColor(jobInstance.getColorDecimal() | 0xFF000000);
        this.jobIconComponent.setItemStack(jobInstance.getIconItem());

        int level = selectedJob.getLevel();
        if (level > 0) {
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(getTotalX() + 26, getTotalY() + Minecraft.getInstance().font.lineHeight, 0);
            guiGraphics.pose().scale(0.75f, 0.75f, 1.0f);
            guiGraphics.drawString(Minecraft.getInstance().font, JobsPlus.API.translatable("gui.jobs.level", level), 0, 0, 0xFF1E1410, false);
            if (level < JobsPlusConfig.maxLevel.get()) {
                guiGraphics.drawString(Minecraft.getInstance().font, JobsPlus.API.translatable("gui.jobs.experience", JobsPlus.formatExp(selectedJob.getExperience()), JobsPlus.formatExp(selectedJob.getExperienceForNextLevel())), 0, Minecraft.getInstance().font.lineHeight, 0xFF1E1410, false);
            } else {
                guiGraphics.drawString(Minecraft.getInstance().font, JobsPlus.API.translatable("gui.jobs.max_level").withStyle(style -> style.withColor(jobInstance.getColorDecimal() | 0xFF000000)), 0, Minecraft.getInstance().font.lineHeight, 0xFF1E1410, false);
            }
            guiGraphics.pose().popPose();

            this.removeWidget(this.startJobButtonWidget);
            if (!this.getWidgets().contains(this.toggleJobStatusBarWidget)) {
                this.addWidget(this.toggleJobStatusBarWidget);
                this.updateParentPosition(getParentX(), getParentY(), parentWidth, parentHeight);
            }
        } else {
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(getTotalX() + 26, getTotalY() + Minecraft.getInstance().font.lineHeight, 0);
            guiGraphics.pose().scale(0.75f, 0.75f, 1.0f);
            if (canStartNewJob()) {
                guiGraphics.drawString(Minecraft.getInstance().font, JobsPlus.API.translatable("gui.jobs.price", JobsPlus.formatCoin(jobInstance.getPrice())), 0, 0, 0xFF1E1410, false);
            } else {
                guiGraphics.drawString(Minecraft.getInstance().font, JobsPlus.API.translatable("gui.jobs.max_jobs", JobsPlusConfig.maxJobs.get()), 0, 0, 0xFFFF5555, false);
            }
            guiGraphics.pose().popPose();
            if (jobInstance.getPrice() > this.state.getCoins() && !canStartFreeJob()) {
                this.removeWidget(this.startJobButtonWidget);
            } else {
                if (!this.getWidgets().contains(this.startJobButtonWidget) && canStartNewJob()) {
                    this.addWidget(this.startJobButtonWidget);
                    this.updateParentPosition(getParentX(), getParentY(), parentWidth, parentHeight);
                }
            }
            this.removeWidget(this.toggleJobStatusBarWidget);
        }

        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick, parentWidth, parentHeight);
    }

    private boolean canStartNewJob() {
        return this.state.getActiveJobCount() < JobsPlusConfig.maxJobs.get();
    }

    private boolean canStartFreeJob() {
        return this.state.getActiveJobCount() < JobsPlusConfig.amountOfFreeJobs.get();
    }
}
