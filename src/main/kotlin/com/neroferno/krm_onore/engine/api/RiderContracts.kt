package com.neroferno.krm_onore.engine.api

import net.minecraft.resources.ResourceLocation

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class RiderModule

enum class FormCategory {
    BASE, UPGRADE, SUPER, FINAL, EXTRA
}

enum class DriverMountType {
    WAIST, ARM, CHEST, HAND
}

data class SeriesDefinition(
    val id: ResourceLocation,
    val iconItemId: ResourceLocation
)

data class DriverDefinition(
    val id: ResourceLocation,
    val seriesId: ResourceLocation,
    val gimmickSlots: Int = 1,
    val defaultRiderId: ResourceLocation,
    val mountType: DriverMountType = DriverMountType.WAIST
) {
    init {
        require(gimmickSlots >= 0) { "Driver '$id' cannot have negative gimmickSlots." }
    }
}

data class RiderForm(
    val id: ResourceLocation,
    val category: FormCategory = FormCategory.BASE,
    val prerequisiteFormId: ResourceLocation? = null,
    val requiredGimmicks: List<ResourceLocation> = emptyList(),
    val complementaryParts: List<ResourceLocation> = emptyList(),
    val strictSlotOrder: Boolean = false,
    val maxHpBonus: Double = 0.0,
    val attackDamage: Double = 0.0,
    val armor: Double = 0.0,
    val armorToughness: Double = 0.0,
    val movementSpeedMultiplier: Double = 1.0,
    val safeFallDistanceBonus: Double = 0.0
)

data class RiderDefinition(
    val id: ResourceLocation,
    val seriesId: ResourceLocation,
    val driverId: ResourceLocation,
    val forms: List<RiderForm>
) {
    init {
        require(forms.isNotEmpty()) { "Rider '$id' must define at least one form." }
    }

    val rootForm: RiderForm get() = forms[0]
}