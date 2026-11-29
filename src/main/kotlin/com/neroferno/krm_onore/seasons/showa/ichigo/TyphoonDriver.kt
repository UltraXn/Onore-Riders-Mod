package com.neroferno.krm_onore.seasons.showa.ichigo

import com.neroferno.krm_onore.engine.api.DriverMountType
import com.neroferno.krm_onore.engine.api.RiderModule
import com.neroferno.krm_onore.engine.dsl.registerDriver

@RiderModule
object TyphoonDriver {
    init {
        registerDriver("typhoon_driver") {
            series("ichigo")
            gimmickSlots = 2
            defaultRider = "ichigo_rider"
            mountType = DriverMountType.WAIST
        }
    }
}