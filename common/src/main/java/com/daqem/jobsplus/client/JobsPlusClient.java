package com.daqem.jobsplus.client;

import com.daqem.jobsplus.JobsPlus;
import com.daqem.jobsplus.client.event.EventItemTooltip;
import com.daqem.jobsplus.client.event.EventKeyPressed;
import com.daqem.jobsplus.client.event.EventPlayerJoin;
import com.daqem.jobsplus.client.event.EventRenderHud;
import org.lwjgl.glfw.GLFW;
import com.daqem.jobsplus.config.JobsPlusClientConfig;
import com.daqem.knot.Knot;
import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.client.ClientLanguageEvent;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

public class JobsPlusClient {

    private static final KeyMapping.Category JOBSPLUS_CATEGORY = new KeyMapping.Category(JobsPlus.API.getId("category"));
    public static final KeyMapping OPEN_MENU = new KeyMapping("key.jobsplus.open_menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, JOBSPLUS_CATEGORY);

    public static void init() {
        JobsPlusClientConfig.init();
        Knot.KEY_MAPPING_REGISTRY.register(OPEN_MENU);
        ClientLanguageEvent.registerConfigTranslations(JobsPlus.MOD_ID);
        registerEvents();
    }

    private static void registerEvents() {
        EventKeyPressed.registerEvent();
        EventRenderHud.registerEvent();
        EventPlayerJoin.registerEvent();
        EventItemTooltip.registerEvent();

        Knot.Events.Client.CHAT_SYSTEM_MESSAGE.register(message -> filterChatMessage(message.getValue()));
        Knot.Events.Client.CHAT_OVERLAY_MESSAGE.register(message -> filterChatMessage(message.getValue()));
    }

    private static EventResult filterChatMessage(Component content) {
        if (content != null && content.getContents() instanceof TranslatableContents translatableContents) {
            if (translatableContents.getKey().equals("jobsplus.job.level_up")) {
                Object[] args = translatableContents.getArgs();
                if (args.length > 0 && args[0] instanceof Component nameComponent) {
                    String playerName = nameComponent.getString();
                    Minecraft minecraft = Minecraft.getInstance();
                    if (minecraft.player != null) {
                        boolean isMe = minecraft.player.getName().getString().equals(playerName);
                        if (isMe) {
                            if (!JobsPlusClientConfig.showYourLevelUpChatMessages.get()) {
                                return EventResult.INTERRUPT_FALSE;
                            }
                        } else {
                            if (!JobsPlusClientConfig.showPlayersLevelUpChatMessages.get()) {
                                return EventResult.INTERRUPT_FALSE;
                            }
                        }
                    }
                }
            }

            if (translatableContents.getKey().equals("jobsplus.job.exp.gain")) {
                if (!JobsPlusClientConfig.showExpAboveHotbar.get()) {
                    return EventResult.INTERRUPT_FALSE;
                }
            }
        }
        return EventResult.PASS;
    }
}
