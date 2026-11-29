package com.neroferno.krm_onore.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.neroferno.krm_onore.attachment.ModAttachments;
import com.neroferno.krm_onore.attachment.RiderPlayerData;
import com.neroferno.krm_onore.client.screen.DriverConfigScreen;
import com.neroferno.krm_onore.engine.item.DriverItem;
import com.neroferno.krm_onore.network.RiderPayloads;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public final class KeyBindings {

    private static final String CATEGORY = "key.categories.krm_revo";

    public static final KeyMapping KEY_TRANSFORM = new KeyMapping(
            "key.krm_revo.transform", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, CATEGORY
    );

    public static final KeyMapping KEY_DRIVER_MENU = new KeyMapping(
            "key.krm_revo.driver_menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, CATEGORY
    );

    public static final KeyMapping[] KEY_FORM_SHORTCUTS = new KeyMapping[] {
            new KeyMapping("key.krm_revo.form_1", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_KP_1, CATEGORY),
            new KeyMapping("key.krm_revo.form_2", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_KP_2, CATEGORY),
            new KeyMapping("key.krm_revo.form_3", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_KP_3, CATEGORY),
            new KeyMapping("key.krm_revo.form_4", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_KP_4, CATEGORY),
            new KeyMapping("key.krm_revo.form_5", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_KP_5, CATEGORY),
            new KeyMapping("key.krm_revo.form_6", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_KP_6, CATEGORY)
    };

    private KeyBindings() {}

    public static void registerMappings(RegisterKeyMappingsEvent event) {
        event.register(KEY_TRANSFORM);
        event.register(KEY_DRIVER_MENU);
        for (KeyMapping shortcut : KEY_FORM_SHORTCUTS) {
            event.register(shortcut);
        }
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;

        while (KEY_TRANSFORM.consumeClick()) {
            PacketDistributor.sendToServer(new RiderPayloads.ToggleTransformPayload());
        }

        while (KEY_DRIVER_MENU.consumeClick()) {
            RiderPlayerData data = ModAttachments.get(mc.player);
            if (data.getDriverStack().getItem() instanceof DriverItem) {
                mc.setScreen(new DriverConfigScreen(data.getDriverStack()));
            } else {
                mc.player.displayClientMessage(Component.translatable("message.krm_revo.no_driver"), true);
            }
        }

        for (int i = 0; i < KEY_FORM_SHORTCUTS.length; i++) {
            while (KEY_FORM_SHORTCUTS[i].consumeClick()) {
                PacketDistributor.sendToServer(new RiderPayloads.SwitchShortcutFormPayload(i));
            }
        }
    }
}