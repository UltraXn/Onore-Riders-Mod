package com.neroferno.krm_onore.engine.registry

import com.neroferno.krm_onore.engine.api.RiderModule
import com.neroferno.krm_onore.KRMRevoMod
import net.neoforged.fml.ModList
import org.objectweb.asm.Type

object RiderModuleLoader {
    private val activeModId = ThreadLocal<String>()

    fun getCurrentModId(): String = activeModId.get() ?: KRMRevoMod.MODID

    fun loadAllModules() {
        val targetAnnotation = Type.getType(RiderModule::class.java)
        for (scanData in ModList.get().allScanData) {
            val ownerModId = scanData.iModInfoData
                .firstOrNull()?.mods?.firstOrNull()?.modId ?: continue

            scanData.annotations
                .filter { it.annotationType == targetAnnotation }
                .forEach { initializeModule(ownerModId, it.clazz.className) }
        }
    }

    private fun initializeModule(modId: String, className: String) {
        activeModId.set(modId)
        try {
            Class.forName(className, true, RiderModuleLoader::class.java.classLoader)
        } finally {
            activeModId.remove()
        }
    }
}