package com.neroferno.krm_onore.seasons.showa.ichigo

import com.neroferno.krm_onore.engine.api.FormCategory
import com.neroferno.krm_onore.engine.api.RiderModule
import com.neroferno.krm_onore.engine.dsl.registerRider

@RiderModule
object IchigoRider {
    init {
        registerRider("ichigo_rider") {
            series("ichigo")
            driver("typhoon_driver")

            form("ichigo_kyugou") {
                category = FormCategory.BASE
                maxHpBonus = 8.0
                attackDamage = 5.5
                armor = 10.0
                armorToughness = 2.0
                movementSpeedMultiplier = 1.15
                safeFallDistanceBonus = 5.0
            }

            form("ichigo_sakurajima") {
                category = FormCategory.UPGRADE
                prerequisiteForm = "ichigo_kyugou"
                requiresGimmicks("sakurajima_emblem")
                maxHpBonus = 10.0
                attackDamage = 6.5
                armor = 12.0
                armorToughness = 2.0
                movementSpeedMultiplier = 1.20
                safeFallDistanceBonus = 6.0
            }

            form("ichigo_shingou") {
                category = FormCategory.SUPER
                prerequisiteForm = "ichigo_sakurajima"
                requiresGimmicks("shingou_converter")
                maxHpBonus = 14.0
                attackDamage = 8.0
                armor = 15.0
                armorToughness = 3.0
                movementSpeedMultiplier = 1.30
                safeFallDistanceBonus = 8.0
            }
        }
    }
}