package com.neroferno.krm_onore.engine.registry

import com.neroferno.krm_onore.engine.api.DriverDefinition
import com.neroferno.krm_onore.engine.api.RiderDefinition
import com.neroferno.krm_onore.engine.api.SeriesDefinition
import com.neroferno.krm_onore.engine.item.DriverItem
import com.neroferno.krm_onore.engine.item.GimmickItem
import com.neroferno.krm_onore.KRMRevoMod
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModList
import net.neoforged.neoforge.registries.DeferredItem
import net.neoforged.neoforge.registries.DeferredRegister

object RiderEngineRegistry {
    private val itemRegisters = mutableMapOf<String, DeferredRegister.Items>()
    private val tabRegisters = mutableMapOf<String, DeferredRegister<CreativeModeTab>>()

    private val seriesMap = mutableMapOf<ResourceLocation, SeriesDefinition>()
    private val driverDefinitionsMap = mutableMapOf<ResourceLocation, DriverDefinition>()
    private val ridersMap = mutableMapOf<ResourceLocation, RiderDefinition>()

    private val driverItemsMap = mutableMapOf<ResourceLocation, DeferredItem<DriverItem>>()
    private val gimmickItemsMap = mutableMapOf<ResourceLocation, DeferredItem<GimmickItem>>()
    private val seriesItemsMap = mutableMapOf<ResourceLocation, MutableList<DeferredItem<out Item>>>()
    private val allItems = mutableListOf<DeferredItem<out Item>>()

    @get:JvmStatic
    val allSeries: Collection<SeriesDefinition> get() = seriesMap.values
    @get:JvmStatic
    val allDrivers: Collection<DriverDefinition> get() = driverDefinitionsMap.values
    @get:JvmStatic
    val allRiders: Collection<RiderDefinition> get() = ridersMap.values

    fun initGlobalTab(modEventBus: IEventBus) {
        val globalIcon = getItemRegister(KRMRevoMod.MODID)
            .register("global_icon_tab") { -> Item(Item.Properties()) }

        val globalTabRegister = getTabRegister(KRMRevoMod.MODID, modEventBus)
        globalTabRegister.register("global_tab") { ->
            CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.${KRMRevoMod.MODID}.global"))
                .icon { ItemStack(globalIcon.get()) }
                .displayItems { _, output -> allItems.forEach { output.accept(it.get()) } }
                .build()
        }
    }

    fun registerSeries(definition: SeriesDefinition) {
        seriesMap[definition.id] = definition
        val tabRegister = getTabRegister(definition.id.namespace)
        tabRegister.register("series_${definition.id.path}") { ->
            CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.${definition.id.namespace}.${definition.id.path}"))
                .icon {
                    val iconItem = BuiltInRegistries.ITEM.getOptional(definition.iconItemId).orElse(Items.IRON_INGOT)
                    ItemStack(iconItem)
                }
                .displayItems { _, output ->
                    seriesItemsMap[definition.id]?.forEach { output.accept(it.get()) }
                }
                .build()
        }
    }

    fun registerDriver(definition: DriverDefinition): DeferredItem<DriverItem> {
        driverDefinitionsMap[definition.id] = definition
        val register = getItemRegister(definition.id.namespace)
        val holder = register.register(definition.id.path) { -> DriverItem(definition.id) }
        driverItemsMap[definition.id] = holder
        allItems.add(holder)
        trackItemInSeries(definition.seriesId, holder)
        return holder
    }

    fun registerGimmick(gimmickId: ResourceLocation, seriesId: ResourceLocation): DeferredItem<GimmickItem> {
        val register = getItemRegister(gimmickId.namespace)
        val holder = register.register(gimmickId.path) { -> GimmickItem(gimmickId, seriesId) }
        gimmickItemsMap[gimmickId] = holder
        allItems.add(holder)
        trackItemInSeries(seriesId, holder)
        return holder
    }

    fun registerRider(definition: RiderDefinition) {
        ridersMap[definition.id] = definition
    }

    private fun trackItemInSeries(seriesId: ResourceLocation, item: DeferredItem<out Item>) {
        val list = seriesItemsMap.getOrPut(seriesId) { mutableListOf() }
        if (item !in list) list.add(item)
    }

    private fun getItemRegister(modId: String): DeferredRegister.Items =
        itemRegisters.getOrPut(modId) {
            DeferredRegister.createItems(modId).also { it.register(resolveEventBus(modId)) }
        }

    private fun getTabRegister(modId: String, explicitBus: IEventBus? = null): DeferredRegister<CreativeModeTab> =
        tabRegisters.getOrPut(modId) {
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, modId).also {
                it.register(explicitBus ?: resolveEventBus(modId))
            }
        }

    private fun resolveEventBus(modId: String): IEventBus =
        ModList.get().getModContainerById(modId)
            .orElseThrow { IllegalStateException("Mod container not found for modId: $modId") }
            .eventBus ?: throw IllegalStateException("EventBus unavailable for modId: $modId")

    @JvmStatic
    fun getSeries(id: ResourceLocation): SeriesDefinition? = seriesMap[id]

    @JvmStatic
    fun getDriverDefinition(id: ResourceLocation): DriverDefinition? = driverDefinitionsMap[id]

    @JvmStatic
    fun getRider(id: ResourceLocation): RiderDefinition? = ridersMap[id]

    @JvmStatic
    fun getGimmicksForSeries(seriesId: ResourceLocation): List<GimmickItem> =
        gimmickItemsMap.values.map { it.get() }.filter { it.seriesId == seriesId }
}