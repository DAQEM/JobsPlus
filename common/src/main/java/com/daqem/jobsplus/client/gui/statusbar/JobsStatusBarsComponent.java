package com.daqem.jobsplus.client.gui.statusbar;

import com.daqem.jobsplus.JobsPlus;
import com.daqem.uilib.gui.hud.HudElement;
import net.minecraft.util.ARGB;
import java.util.Optional;
import com.daqem.jobsplus.config.JobsPlusClientConfig;
import com.daqem.jobsplus.player.JobsPlayer;
import com.daqem.jobsplus.player.job.Job;
import com.daqem.uilib.gui.component.EmptyComponent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class JobsStatusBarsComponent extends EmptyComponent {

    private final Map<Identifier, JobStatusBarComponent> statusbarComponents = new HashMap<>();
    private final JobsPlayer jobsPlayer;

    public JobsStatusBarsComponent(JobsPlayer jobsPlayer) {
        super(0, 0, 0, 0);
        this.jobsPlayer = jobsPlayer;
    }

    /** Measures owned, selected jobs before UILib computes the anchor or hit box. */
    public Optional<HudElement> element() {
        measure();
        if (getHeight() <= 0 || getWidth() <= 0) return Optional.empty();
        return Optional.of(new HudElement(JobsPlus.API.translatable("gui.hud_editor.bars"),
                getWidth(), getHeight(), StatusBarPlacement.load(), this::draw, StatusBarPlacement::save));
    }

    private void measure() {
        List<String> jobs = JobsPlusClientConfig.jobStatusBarJobs.get();

        statusbarComponents.keySet().removeIf(resourceLocation -> {
            if (!jobs.contains(resourceLocation.toString()) ||
                    !statusbarComponents.get(resourceLocation).represents(jobsPlayer.jobsplus$getJob(resourceLocation))) {
                this.removeComponent(statusbarComponents.get(resourceLocation));
                return true;
            }
            return false;
        });

        // Handle addition and removal of status bar components based on config
        for (String jobLocation : jobs) {
            Identifier resourceLocation = Identifier.tryParse(jobLocation);
            if (resourceLocation != null && !statusbarComponents.containsKey(resourceLocation)) {
                Job job = jobsPlayer.jobsplus$getJob(resourceLocation);
                if (job == null) continue;
                JobStatusBarComponent component = new JobStatusBarComponent(job);
                statusbarComponents.put(resourceLocation, component);
                this.addComponent(component);
            }
        }
        // Align components vertically based on their job level
        AtomicInteger yOffset = new AtomicInteger(0);
        statusbarComponents.values().stream()
                .sorted((a, b) -> Integer.compare(b.getJobLevel(), a.getJobLevel()))
                .forEach(component -> {
                    component.measure();
                    component.setY(yOffset.getAndAdd(component.getHeight() + 2) + 3);
                    component.setX(3);
                });

        // Update the height of this container component
        int height = yOffset.get();
        this.setHeight(height > 0 ? height - 2 + 6 : 0);
        this.setWidth(JobsPlusClientConfig.jobStatusBarWidth.get() + 6);

    }

    @Override
    public void extractRenderStateBase(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, int width, int height) {
        measure();
        draw(graphics, 1);
    }

    private void draw(GuiGraphicsExtractor guiGraphics, float opacity) {
        statusbarComponents.values().forEach(component -> component.setOpacity(opacity));
        if (JobsPlusClientConfig.jobStatusBarBackgroundEnabled.get() && !statusbarComponents.isEmpty()) {
            int border = ARGB.multiplyAlpha(JobsPlusClientConfig.jobStatusBarBackgroundBorderColor.get().intValue(), opacity);
            guiGraphics.fill(
                    this.getX(),
                    this.getY(),
                    this.getX() + this.getWidth(),
                    this.getY() + this.getHeight(),
                    ARGB.multiplyAlpha(JobsPlusClientConfig.jobStatusBarBackgroundColor.get().intValue(), opacity)
            );
            guiGraphics.horizontalLine(
                    this.getX(),
                    this.getX() + this.getWidth() - 1,
                    this.getY(),
                    border
            );
            guiGraphics.horizontalLine(
                    this.getX(),
                    this.getX() + this.getWidth() - 1,
                    this.getY() + this.getHeight() - 1,
                    border
            );
            guiGraphics.verticalLine(
                    this.getX(),
                    this.getY(),
                    this.getY() + this.getHeight(),
                    border
            );
            guiGraphics.verticalLine(
                    this.getX() + this.getWidth() - 1,
                    this.getY(),
                    this.getY() + this.getHeight(),
                    border
            );
        }

        // Render the components
        super.extractRenderStateBase(guiGraphics, guiGraphics.mouseX(), guiGraphics.mouseY(), guiGraphics.partialTicks(), guiGraphics.guiWidth(), guiGraphics.guiHeight());
    }
}
