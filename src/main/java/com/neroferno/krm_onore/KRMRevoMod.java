package com.neroferno.krm_onore;

import com.mojang.logging.LogUtils;
import com.neroferno.krm_onore.attachment.ModAttachments;
import com.neroferno.krm_onore.command.KrmCommands;
import com.neroferno.krm_onore.command.ModGameRules;
import com.neroferno.krm_onore.engine.KRMRevoEngine;
import com.neroferno.krm_onore.engine.registry.RiderEngineRegistry;
import com.neroferno.krm_onore.network.RiderPayloads;
import com.neroferno.krm_onore.transform.RiderCombatEvents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(KRMRevoMod.MODID)
public class KRMRevoMod {
    public static final String MODID = "krm_revo";
    public static final Logger LOGGER = LogUtils.getLogger();

    public KRMRevoMod(IEventBus modEventBus) {
        KRMRevoEngine.INSTANCE.init(modEventBus);
        ModAttachments.register(modEventBus);
        ModGameRules.register();

        modEventBus.addListener(RiderPayloads::register);
        modEventBus.addListener(this::onLoadComplete);

        RiderCombatEvents.register(NeoForge.EVENT_BUS);
        NeoForge.EVENT_BUS.addListener(KrmCommands::onRegisterCommands);
    }

    private void onLoadComplete(FMLLoadCompleteEvent event) {
        int totalForms = RiderEngineRegistry.getAllRiders().stream()
                .mapToInt(r -> r.getForms().size())
                .sum();

        LOGGER.info("[KRM Engine] Carga completada -> Series: {}, Drivers: {}, Riders: {}, Formas totales: {}",
                RiderEngineRegistry.getAllSeries().size(),
                RiderEngineRegistry.getAllDrivers().size(),
                RiderEngineRegistry.getAllRiders().size(),
                totalForms
        );
    }
}
