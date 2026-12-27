package com.daqem.jobsplus.client;

import com.daqem.knot.Knot;
import com.daqem.knot.events.EventResult;
import com.daqem.jobsplus.client.translator.ConfigTranslator;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import com.daqem.jobsplus.client.event.EventItemTooltip;
import com.daqem.jobsplus.client.event.EventPlayerJoin;
import com.daqem.jobsplus.client.event.EventRenderHud;

import com.daqem.jobsplus.client.event.EventKeyPressed;
import com.daqem.jobsplus.config.JobsPlusClientConfig;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;

public class JobsPlusClient {

    private static final String JOBSPLUS_CATEGORY = "key.category.jobsplus.category";
    public static final KeyMapping OPEN_MENU = new KeyMapping("key.jobsplus.open_menu", InputConstants.Type.KEYSYM, InputConstants.KEY_J, JOBSPLUS_CATEGORY);

    public static void init() {
        JobsPlusClientConfig.init();
        Knot.KEY_MAPPING_REGISTRY.register(OPEN_MENU);
        Knot.Events.Client.LANGUAGE_LOAD_TRANSLATIONS.register(ConfigTranslator::load);
        Knot.Events.Client.CHAT_SYSTEM_MESSAGE.register(message -> {
            if (message.getValue().getContents() instanceof TranslatableContents text) {
                if (text.getKey().equals("jobsplus.job.exp.gain") && !JobsPlusClientConfig.showExpAboveHotbar.get()) {
                    return EventResult.INTERRUPT_FALSE;
                }
                var player = Minecraft.getInstance().player;
                if (text.getKey().equals("jobsplus.job.level_up") && player != null
                        && text.getArgs().length > 0 && text.getArgs()[0] instanceof Component name) {
                    boolean self = player.getName().getString().equals(name.getString());
                    if (!(self ? JobsPlusClientConfig.showYourLevelUpChatMessages.get() : JobsPlusClientConfig.showPlayersLevelUpChatMessages.get())) {
                        return EventResult.INTERRUPT_FALSE;
                    }
                }
            }
            return EventResult.PASS;
        });
        registerEvents();
    }

    private static void registerEvents() {
        EventKeyPressed.registerEvent();
        EventRenderHud.registerEvent();
        EventPlayerJoin.registerEvent();
        EventItemTooltip.registerEvent();
    }
}
