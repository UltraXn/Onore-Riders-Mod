package com.neroferno.krm_onore.engine.dsl

import com.neroferno.krm_onore.KRMRevoMod
import com.neroferno.krm_onore.engine.api.FormCategory
import com.neroferno.krm_onore.engine.api.RiderDefinition
import com.neroferno.krm_onore.engine.api.RiderForm
import com.neroferno.krm_onore.engine.registry.RiderEngineRegistry
import com.neroferno.krm_onore.engine.registry.RiderModuleLoader

import net.minecraft.core.component.DataComponentType
import net.minecraft.core.registries.Registries
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.resources.ResourceLocation
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister

@RiderEngineDsl
class FormBuilder(
    private val modId: String,
    private val formId: ResourceLocation
) {
    var category: FormCategory = FormCategory.BASE
    var prerequisiteForm: String? = null
    var strictSlotOrder: Boolean = false

    var maxHpBonus: Double = 0.0
    var attackDamage: Double = 0.0
    var armor: Double = 0.0
    var armorToughness: Double = 0.0
    var movementSpeedMultiplier: Double = 1.0
    var safeFallDistanceBonus: Double = 0.0

    private val requiredGimmicks = mutableListOf<ResourceLocation>()
    private val complementaryParts = mutableListOf<ResourceLocation>()

    fun requiresGimmicks(vararg gimmickNames: String) {
        gimmickNames.forEach { requiredGimmicks.add(resolveResourceId(modId, it)) }
    }

    fun complementaryParts(vararg partIds: String) {
        partIds.forEach { complementaryParts.add(resolveResourceId(modId, it)) }
    }

    internal fun build(rootFormId: ResourceLocation?): RiderForm {
        val resolvedPrereq = when {
            rootFormId == null -> null
            prerequisiteForm != null -> resolveResourceId(modId, prerequisiteForm!!)
            else -> rootFormId
        }

        return RiderForm(
            id = formId,
            category = category,
            prerequisiteFormId = resolvedPrereq,
            requiredGimmicks = requiredGimmicks.toList(),
            complementaryParts = complementaryParts.toList(),
            strictSlotOrder = strictSlotOrder,
            maxHpBonus = maxHpBonus,
            attackDamage = attackDamage,
            armor = armor,
            armorToughness = armorToughness,
            movementSpeedMultiplier = movementSpeedMultiplier,
            safeFallDistanceBonus = safeFallDistanceBonus
        )
    }
}


@RiderEngineDsl
class RiderBuilder(private val modId: String, private val name: String) {
    private var seriesName: String = name.removeSuffix("_rider")
    private var driverName: String = "${name.removeSuffix("_rider")}_driver"
    private val forms = mutableListOf<RiderForm>()

    fun series(seriesId: String) {
        this.seriesName = seriesId
    }

    fun driver(driverId: String) {
        this.driverName = driverId
    }

    fun form(formName: String, block: FormBuilder.() -> Unit) {
        val formId = resolveResourceId(modId, formName)
        val rootId = forms.firstOrNull()?.id
        val built = FormBuilder(modId, formId).apply(block).build(rootId)
        forms.add(built)
    }

    internal fun buildAndRegister() {
        val formIds = forms.map { it.id }.toSet()
        forms.forEach { form ->
            val prereq = form.prerequisiteFormId
            require(prereq == null || prereq in formIds) {
                "Form '${form.id}' references unknown prerequisiteForm '$prereq'."
            }
        }

        val definition = RiderDefinition(
            id = ResourceLocation.fromNamespaceAndPath(modId, name),
            seriesId = resolveResourceId(modId, seriesName),
            driverId = resolveResourceId(modId, driverName),
            forms = forms.toList()
        )
        RiderEngineRegistry.registerRider(definition)
    }
}

fun registerRider(name: String, block: RiderBuilder.() -> Unit) {
    val modId = RiderModuleLoader.getCurrentModId()
    RiderBuilder(modId, name).apply(block).buildAndRegister()
}