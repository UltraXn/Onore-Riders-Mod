package com.neroferno.krm_onore.engine

import com.neroferno.krm_onore.engine.component.ModDataComponents
import com.neroferno.krm_onore.engine.registry.RiderEngineRegistry
import com.neroferno.krm_onore.engine.registry.RiderModuleLoader
import net.neoforged.bus.api.IEventBus

object KRMRevoEngine {
    fun init(modEventBus: IEventBus) {
        ModDataComponents.register(modEventBus)
        RiderEngineRegistry.initGlobalTab(modEventBus)
        RiderModuleLoader.loadAllModules()
    }
}
