package com.neroferno.krm_onore.engine.registry

import com.neroferno.krm_onore.engine.api.RiderDefinition
import com.neroferno.krm_onore.engine.api.RiderForm
import net.minecraft.resources.ResourceLocation

data class ResolvedTransformation(
    val rider: RiderDefinition,
    val form: RiderForm
)

object FormResolver {
    @JvmStatic
    @JvmOverloads
    fun resolve(
        driverId: ResourceLocation,
        activeGimmicks: List<ResourceLocation>,
        preferredRiderId: ResourceLocation? = null
    ): ResolvedTransformation? {
        val compatibleRiders = RiderEngineRegistry.allRiders.filter { it.driverId == driverId }
        if (compatibleRiders.isEmpty()) return null

        val normalizedInput = activeGimmicks.sorted()

        for (rider in compatibleRiders) {
            val exactMatch = rider.forms.firstOrNull { form ->
                if (form.requiredGimmicks.isEmpty()) false
                else if (form.strictSlotOrder) form.requiredGimmicks == activeGimmicks
                else form.requiredGimmicks.sorted() == normalizedInput
            }
            if (exactMatch != null) return ResolvedTransformation(rider, exactMatch)
        }

        val driverDefaultRiderId = RiderEngineRegistry.getDriverDefinition(driverId)?.defaultRiderId
        val targetRiderId = preferredRiderId ?: driverDefaultRiderId

        val resolvedRider = targetRiderId?.let { id -> compatibleRiders.firstOrNull { it.id == id } }
            ?: compatibleRiders.first()

        val fallbackForm = resolvedRider.forms.firstOrNull { it.requiredGimmicks.isEmpty() }
            ?: resolvedRider.rootForm

        return ResolvedTransformation(resolvedRider, fallbackForm)
    }
}