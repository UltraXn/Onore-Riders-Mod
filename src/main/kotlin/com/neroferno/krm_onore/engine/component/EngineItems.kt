package com.neroferno.krm_onore.engine.item

import com.neroferno.krm_onore.engine.component.ModDataComponents
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack

open class DriverItem(
    val driverId: ResourceLocation,
    properties: Properties = Properties().stacksTo(1)
) : Item(properties) {

    fun getUnlockedGimmicks(stack: ItemStack): List<ResourceLocation> =
        stack.getOrDefault(ModDataComponents.unlockedGimmicksType(), emptyList())

    fun setUnlockedGimmicks(stack: ItemStack, gimmicks: List<ResourceLocation>) {
        stack.set(ModDataComponents.unlockedGimmicksType(), gimmicks.distinct())
    }

    fun getFormShortcuts(stack: ItemStack): List<ResourceLocation> =
        stack.getOrDefault(ModDataComponents.formShortcutsType(), emptyList())

    fun setFormShortcuts(stack: ItemStack, shortcuts: List<ResourceLocation>) {
        stack.set(ModDataComponents.formShortcutsType(), shortcuts.take(6))
    }
}

open class GimmickItem(
    val gimmickId: ResourceLocation,
    val seriesId: ResourceLocation,
    properties: Properties = Properties().stacksTo(16)
) : Item(properties)