package com.neroferno.krm_onore.engine.component

import com.neroferno.krm_onore.KRMRevoMod
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.registries.Registries
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.resources.ResourceLocation
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister

object ModDataComponents {
    val REGISTER: DeferredRegister.DataComponents =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, KRMRevoMod.MODID)

    val UNLOCKED_GIMMICKS: DeferredHolder<DataComponentType<*>, DataComponentType<List<ResourceLocation>>> =
        REGISTER.registerComponentType("unlocked_gimmicks") { builder ->
            builder
                .persistent(ResourceLocation.CODEC.listOf())
                .networkSynchronized(ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()))
        }

    val FORM_SHORTCUTS: DeferredHolder<DataComponentType<*>, DataComponentType<List<ResourceLocation>>> =
        REGISTER.registerComponentType("form_shortcuts") { builder ->
            builder
                .persistent(ResourceLocation.CODEC.listOf())
                .networkSynchronized(ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()))
        }

    @JvmStatic
    fun unlockedGimmicksType(): DataComponentType<List<ResourceLocation>> = UNLOCKED_GIMMICKS.get()

    @JvmStatic
    fun formShortcutsType(): DataComponentType<List<ResourceLocation>> = FORM_SHORTCUTS.get()

    fun register(modEventBus: IEventBus) {
        REGISTER.register(modEventBus)
    }
}