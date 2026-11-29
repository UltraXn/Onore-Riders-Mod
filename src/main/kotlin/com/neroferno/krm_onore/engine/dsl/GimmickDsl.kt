package com.neroferno.krm_onore.engine.dsl

import com.neroferno.krm_onore.engine.registry.RiderEngineRegistry
import com.neroferno.krm_onore.engine.registry.RiderModuleLoader
import net.minecraft.resources.ResourceLocation

@RiderEngineDsl
class GimmickBatchBuilder(private val modId: String, private val seriesId: ResourceLocation) {
    fun gimmick(name: String) {
        val id = ResourceLocation.fromNamespaceAndPath(modId, name)
        RiderEngineRegistry.registerGimmick(id, seriesId)
    }
}

fun registerGimmicks(series: String, block: GimmickBatchBuilder.() -> Unit) {
    val modId = RiderModuleLoader.getCurrentModId()
    val seriesId = resolveResourceId(modId, series)
    GimmickBatchBuilder(modId, seriesId).apply(block)
}