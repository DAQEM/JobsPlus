package com.daqem.jobsplus.client.gui.statusbar;

import com.daqem.jobsplus.config.JobsPlusClientConfig;
import com.daqem.uilib.gui.hud.HudPlacement;
import com.daqem.uilib.gui.hud.HudPlacement.Anchor;

/** Converts the original status_bar config, including its extra bottom pixel, to UILib coordinates. */
record StatusBarPlacement(JobStatusBarAlignmentHorizontal horizontal, JobStatusBarAlignmentVertical vertical,
                          int x, int y, float scale, float opacity, boolean visible) {
    static HudPlacement load() {
        return new StatusBarPlacement(JobsPlusClientConfig.jobStatusBarHorizontalAlignment.get(),
                JobsPlusClientConfig.jobStatusBarVerticalAlignment.get(),
                JobsPlusClientConfig.jobStatusBarXOffset.get(), JobsPlusClientConfig.jobStatusBarYOffset.get(),
                JobsPlusClientConfig.jobStatusBarScale.get().floatValue(),
                JobsPlusClientConfig.jobStatusBarOpacity.get().floatValue(),
                JobsPlusClientConfig.jobStatusBarVisible.get()).toHud();
    }

    HudPlacement toHud() {
        Anchor h = switch (horizontal) {
            case LEFT -> Anchor.START;
            case CENTER -> Anchor.CENTER;
            case RIGHT -> Anchor.END;
        };
        Anchor v = switch (vertical) {
            case TOP -> Anchor.START;
            case CENTER -> Anchor.CENTER;
            case BOTTOM -> Anchor.END;
        };
        return new HudPlacement(h, v, x, v == Anchor.END ? y + 1 : y, scale, opacity, visible);
    }

    static StatusBarPlacement fromHud(HudPlacement p) {
        var h = switch (p.horizontal()) {
            case START -> JobStatusBarAlignmentHorizontal.LEFT;
            case CENTER -> JobStatusBarAlignmentHorizontal.CENTER;
            case END -> JobStatusBarAlignmentHorizontal.RIGHT;
        };
        var v = switch (p.vertical()) {
            case START -> JobStatusBarAlignmentVertical.TOP;
            case CENTER -> JobStatusBarAlignmentVertical.CENTER;
            case END -> JobStatusBarAlignmentVertical.BOTTOM;
        };
        return new StatusBarPlacement(h, v, p.offsetX(), p.vertical() == Anchor.END ? p.offsetY() - 1 : p.offsetY(),
                p.scale(), p.opacity(), p.visible());
    }

    static void save(HudPlacement placement) {
        var settings = fromHud(placement);
        JobsPlusClientConfig.jobStatusBarHorizontalAlignment.set(settings.horizontal);
        JobsPlusClientConfig.jobStatusBarVerticalAlignment.set(settings.vertical);
        JobsPlusClientConfig.jobStatusBarXOffset.set(settings.x);
        JobsPlusClientConfig.jobStatusBarYOffset.set(settings.y);
        JobsPlusClientConfig.jobStatusBarScale.set((double) settings.scale);
        JobsPlusClientConfig.jobStatusBarOpacity.set((double) settings.opacity);
        JobsPlusClientConfig.jobStatusBarVisible.set(settings.visible);
        JobsPlusClientConfig.config.save();
    }
}
