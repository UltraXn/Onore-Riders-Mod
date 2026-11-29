package com.neroferno.krm_onore.content.kuuga

import com.neroferno.krm_onore.engine.api.FormCategory
import com.neroferno.krm_onore.engine.api.RiderModule
import com.neroferno.krm_onore.engine.dsl.registerRider

@RiderModule
object KuugaRider {
    init {
        registerRider("kuuga_rider") {
            series("kuuga")
            driver("arcle_driver")

            form("kuuga_growing") {
                category = FormCategory.BASE
                maxHpBonus = 4.0
                attackDamage = 3.0
                armor = 6.0
                armorToughness = 0.0
                movementSpeedMultiplier = 1.05
                safeFallDistanceBonus = 3.0
            }

            form("kuuga_mighty") {
                category = FormCategory.BASE
                prerequisiteForm = "kuuga_growing"
                requiresGimmicks("mighty_spirit")
                maxHpBonus = 10.0
                attackDamage = 6.0
                armor = 12.0
                armorToughness = 2.0
                movementSpeedMultiplier = 1.15
                safeFallDistanceBonus = 6.0
            }

            form("kuuga_dragon") {
                category = FormCategory.UPGRADE
                prerequisiteForm = "kuuga_mighty"
                requiresGimmicks("dragon_rod")
                maxHpBonus = 8.0
                attackDamage = 4.5
                armor = 8.0
                armorToughness = 1.0
                movementSpeedMultiplier = 1.35
                safeFallDistanceBonus = 12.0
            }

            form("kuuga_pegasus") {
                category = FormCategory.UPGRADE
                prerequisiteForm = "kuuga_mighty"
                requiresGimmicks("pegasus_bowgun")
                maxHpBonus = 8.0
                attackDamage = 4.0
                armor = 8.0
                armorToughness = 1.0
                movementSpeedMultiplier = 1.20
                safeFallDistanceBonus = 8.0
            }

            form("kuuga_titan") {
                category = FormCategory.UPGRADE
                prerequisiteForm = "kuuga_mighty"
                requiresGimmicks("titan_sword")
                maxHpBonus = 16.0
                attackDamage = 8.5
                armor = 18.0
                armorToughness = 4.0
                movementSpeedMultiplier = 0.90
                safeFallDistanceBonus = 3.0
            }
        }
    }
}