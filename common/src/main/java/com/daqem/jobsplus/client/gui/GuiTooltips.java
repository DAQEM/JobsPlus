package com.daqem.jobsplus.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * On 1.20.1 a tooltip drawn while a component renders is cut off by the active scissor area and ends up below
 * everything that renders after it. Handing it to the current screen draws it last, above the whole screen.
 */
public final class GuiTooltips {

    private GuiTooltips() {
    }

    public static boolean containsPoint(ScreenRectangle rectangle, int x, int y) {
        return x >= rectangle.left() && x < rectangle.right() && y >= rectangle.top() && y < rectangle.bottom();
    }

    /**
     * Shows the tooltip at the mouse once the screen has rendered. The first tooltip of a frame wins.
     */
    public static void setForNextRenderPass(List<Component> lines) {
        Screen screen = Minecraft.getInstance().screen;
        if (screen != null) {
            screen.setTooltipForNextRenderPass(
                    lines.stream().map(Component::getVisualOrderText).toList(),
                    DefaultTooltipPositioner.INSTANCE,
                    false
            );
        }
    }
}
