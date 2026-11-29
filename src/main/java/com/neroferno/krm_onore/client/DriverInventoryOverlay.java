package com.neroferno.krm_onore.client;

import com.neroferno.krm_onore.menu.DriverSlotInjector;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;

public final class DriverInventoryOverlay {

    private static final ResourceLocation SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/slot");

    private DriverInventoryOverlay() {}

    public static void onRenderInventoryBackground(ContainerScreenEvent.Render.Background event) {
        if (!(event.getContainerScreen() instanceof InventoryScreen screen)) return;

        int x = screen.getGuiLeft() + DriverSlotInjector.SLOT_X - 1;
        int y = screen.getGuiTop() + DriverSlotInjector.SLOT_Y - 1;
        event.getGuiGraphics().blitSprite(SLOT_SPRITE, x, y, 18, 18);
    }
}