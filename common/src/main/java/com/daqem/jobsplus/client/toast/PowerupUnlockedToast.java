package com.daqem.jobsplus.client.toast;

import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.integration.arc.holder.holders.powerup.PowerupInstance;
import com.daqem.uilib.util.GuiSprites;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class PowerupUnlockedToast implements Toast {
    private static final ResourceLocation BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("toast/recipe");
    private static final long DISPLAY_TIME = 5000L;
    private final List<PowerupInstance> powerups = new ArrayList<>();
    private long lastChanged;
    private boolean changed;

    @Override
    public @NotNull Visibility render(@NotNull GuiGraphics guiGraphics, @NotNull ToastComponent toastComponent, long timeSinceLastVisible) {
        if (this.changed) {
            this.lastChanged = timeSinceLastVisible;
            this.changed = false;
        }

        if (this.powerups.isEmpty()) {
            return Visibility.HIDE;
        }

        double displayTime = DISPLAY_TIME * toastComponent.getNotificationDisplayTimeMultiplier();
        PowerupInstance entry = this.powerups.get((int) (timeSinceLastVisible / Math.max(1.0, displayTime / this.powerups.size()) % this.powerups.size()));
        GuiSprites.blit(guiGraphics, BACKGROUND_SPRITE, 0, 0, this.width(), this.height());
        guiGraphics.drawString(toastComponent.getMinecraft().font, entry.getName(), 30, 7, -11534256, false);
        guiGraphics.drawString(toastComponent.getMinecraft().font, JobsPlus.API.translatable("job.powerup_unlocked.toast"), 30, 18, -16777216, false);
        guiGraphics.renderFakeItem(entry.getIcon(), 8, 8);

        return timeSinceLastVisible - this.lastChanged >= displayTime ? Visibility.HIDE : Visibility.SHOW;
    }

    private void addItem(PowerupInstance powerup) {
        this.powerups.add(powerup);
        this.changed = true;
    }

    public static void addOrUpdate(ToastComponent toastComponent, PowerupInstance powerup) {
        PowerupUnlockedToast powerupUnlockedToast = toastComponent.getToast(PowerupUnlockedToast.class, NO_TOKEN);
        if (powerupUnlockedToast == null) {
            powerupUnlockedToast = new PowerupUnlockedToast();
            toastComponent.addToast(powerupUnlockedToast);
        }
        powerupUnlockedToast.addItem(powerup);
    }
}
