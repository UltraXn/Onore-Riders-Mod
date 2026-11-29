package com.neroferno.krm_onore.engine.dsl

import com.neroferno.krm_onore.engine.api.SeriesDefinition
import com.neroferno.krm_onore.engine.registry.RiderEngineRegistry
import com.neroferno.krm_onore.engine.registry.RiderModuleLoader
import net.minecraft.resources.ResourceLocation

@RiderEngineDsl
class SeriesBuilder(private val modId: String, private val name: String) {
    var iconItem: String = "${name}_driver"

    internal fun build(): SeriesDefinition = SeriesDefinition(
        id = ResourceLocation.fromNamespaceAndPath(modId, name),
        iconItemId = resolveResourceId(modId, iconItem)
    )
}

fun registerSeries(name: String, block: SeriesBuilder.() -> Unit = {}) {
    val modId = RiderModuleLoader.getCurrentModId()
    val definition = SeriesBuilder(modId, name).apply(block).build()
    RiderEngineRegistry.registerSeries(definition)
}