package com.neroferno.krm_onore.engine.dsl

import com.neroferno.krm_onore.engine.api.DriverDefinition
import com.neroferno.krm_onore.engine.api.DriverMountType
import com.neroferno.krm_onore.engine.registry.RiderEngineRegistry
import com.neroferno.krm_onore.engine.registry.RiderModuleLoader
import net.minecraft.resources.ResourceLocation

@RiderEngineDsl
class DriverBuilder(private val modId: String, private val name: String) {
    private var seriesName: String = name
    var gimmickSlots: Int = 1
    var defaultRider: String = name
    var mountType: DriverMountType = DriverMountType.WAIST

    fun series(seriesId: String) {
        this.seriesName = seriesId
    }

    internal fun build(): DriverDefinition = DriverDefinition(
        id = ResourceLocation.fromNamespaceAndPath(modId, name),
        seriesId = resolveResourceId(modId, seriesName),
        gimmickSlots = gimmickSlots,
        defaultRiderId = resolveResourceId(modId, defaultRider),
        mountType = mountType
    )
}

fun registerDriver(name: String, block: DriverBuilder.() -> Unit) {
    val modId = RiderModuleLoader.getCurrentModId()
    val definition = DriverBuilder(modId, name).apply(block).build()
    RiderEngineRegistry.registerDriver(definition)
}