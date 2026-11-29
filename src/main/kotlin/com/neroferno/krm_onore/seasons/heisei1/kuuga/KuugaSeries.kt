package com.neroferno.krm_onore.seasons.heisei1.kuuga

import com.neroferno.krm_onore.engine.api.RiderModule
import com.neroferno.krm_onore.engine.dsl.registerSeries

@RiderModule
object KuugaSeries {
    init {
        registerSeries("kuuga") {
            iconItem = "arcle_driver" // Item ID used as creative tab icon
        }
    }
}