package com.neroferno.krm_onore.seasons.showa.ichigo

import com.neroferno.krm_onore.engine.api.RiderModule
import com.neroferno.krm_onore.engine.dsl.registerSeries

@RiderModule
object IchigoSeries {
    init {
        registerSeries("ichigo") {
            iconItem = "typhoon_driver"
        }
    }
}