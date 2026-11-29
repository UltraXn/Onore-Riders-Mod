package com.neroferno.krm_onore.engine.dsl

import net.minecraft.resources.ResourceLocation

@DslMarker
annotation class RiderEngineDsl

internal fun resolveResourceId(defaultModId: String, raw: String): ResourceLocation =
    if (':' in raw) ResourceLocation.parse(raw)
    else ResourceLocation.fromNamespaceAndPath(defaultModId, raw)