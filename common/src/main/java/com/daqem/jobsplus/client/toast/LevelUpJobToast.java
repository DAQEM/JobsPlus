package com.daqem.jobsplus.client.toast;

import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.integration.arc.holder.holders.job.JobInstance;
import com.daqem.uilib.util.GuiSprites;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class LevelUpJobToast implements Toast {
    private static final ResourceLocation BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("toast/recipe");
    private static final long DISPLAY_TIME = 5000L;
    private final List<Entry> jobInstances = new ArrayList<>();
    private long lastChanged;
    private boolean changed;

    @Override
    public @NotNull Visibility render(@NotNull GuiGraphics guiGraphics, @NotNull ToastComponent toastComponent, long timeSinceLastVisible) {
        if (this.changed) {
            this.lastChanged = timeSinceLastVisible;
            this.changed = false;
        }

        if (this.jobInstances.isEmpty()) {
            return Visibility.HIDE;
        }

        double displayTime = DISPLAY_TIME * toastComponent.getNotificationDisplayTimeMultiplier();
        Entry entry = this.jobInstances.get((int) (timeSinceLastVisible / Math.max(1.0, displayTime / this.jobInstances.size()) % this.jobInstances.size()));
        GuiSprites.blit(guiGraphics, BACKGROUND_SPRITE, 0, 0, this.width(), this.height());
        guiGraphics.drawString(toastComponent.getMinecraft().font, entry.jobInstance.getName(), 30, 7, -11534256, false);
        guiGraphics.drawString(toastComponent.getMinecraft().font, JobsPlus.API.translatable("job.level_up.toast", entry.level), 30, 18, -16777216, false);
        guiGraphics.renderFakeItem(entry.jobInstance.getIconItem(), 8, 8);

        return timeSinceLastVisible - this.lastChanged >= displayTime ? Visibility.HIDE : Visibility.SHOW;
    }

    private void addItem(JobInstance jobInstance, int level) {
        this.jobInstances.add(new Entry(jobInstance, level));
        this.changed = true;
    }

    public static void addOrUpdate(ToastComponent toastComponent, JobInstance jobInstance, int level) {
        LevelUpJobToast levelUpJobToast = toastComponent.getToast(LevelUpJobToast.class, NO_TOKEN);
        if (levelUpJobToast == null) {
            levelUpJobToast = new LevelUpJobToast();
            toastComponent.addToast(levelUpJobToast);
        }
        levelUpJobToast.addItem(jobInstance, level);
    }

    record Entry(JobInstance jobInstance, int level) {
    }
}
