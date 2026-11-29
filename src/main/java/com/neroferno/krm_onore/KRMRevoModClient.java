package com.neroferno.krm_onore;

import com.neroferno.krm_onore.client.DriverInventoryOverlay;
import com.neroferno.krm_onore.client.KeyBindings;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = KRMRevoMod.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = KRMRevoMod.MODID, value = Dist.CLIENT)
public class KRMRevoModClient {

    public KRMRevoModClient(IEventBus modEventBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        modEventBus.addListener(KeyBindings::registerMappings);

        NeoForge.EVENT_BUS.addListener(KeyBindings::onClientTick);
        NeoForge.EVENT_BUS.addListener(DriverInventoryOverlay::onRenderInventoryBackground);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        KRMRevoMod.LOGGER.info("HELLO FROM CLIENT SETUP");
        KRMRevoMod.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
    }
}