package com.daqem.jobsplus.client.gui.statusbar;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatusBarPlacementTest {
    @Test
    void oldOffsetsRetainExactCoordinatesOnResize() {
        for (var h : JobStatusBarAlignmentHorizontal.values()) {
            for (var v : JobStatusBarAlignmentVertical.values()) {
                var old = new StatusBarPlacement(h, v, -4, 3, 1, 1, true);
                var hud = old.toHud();
                assertEquals(old, StatusBarPlacement.fromHud(hud));
                for (int width : new int[]{320, 511}) {
                    assertEquals(switch (h) {
                        case LEFT -> -4;
                        case CENTER -> (width - 126) / 2 - 4;
                        case RIGHT -> width - 126 + 4;
                    }, hud.x(width, 126));
                    assertEquals(switch (v) {
                        case TOP -> 3;
                        case CENTER -> (width - 18) / 2 + 3;
                        case BOTTOM -> width - 18 - 4;
                    }, hud.y(width, 18));
                }
            }
        }
    }

    @Test
    void snappedAndEdgePositionsSurviveSaveAndReopen() {
        var hud = new StatusBarPlacement(JobStatusBarAlignmentHorizontal.RIGHT,
                JobStatusBarAlignmentVertical.BOTTOM, 3, 3, 1.5f, .4f, false).toHud();
        var centered = hud.move(200, 150, 103, 72, true);
        assertEquals(100, centered.x(350, 100));
        assertEquals(75, centered.y(180, 20));
        assertEquals(centered, StatusBarPlacement.fromHud(centered).toHud());
        var bottom = centered.move(200, 150, 200, 150, false);
        assertEquals(-1, StatusBarPlacement.fromHud(bottom).y());
        assertEquals(bottom, StatusBarPlacement.fromHud(bottom).toHud());
    }
}
