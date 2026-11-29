package com.neroferno.krm_onore.content.kuuga

import com.neroferno.krm_onore.engine.api.DriverMountType
import com.neroferno.krm_onore.engine.api.RiderModule
import com.neroferno.krm_onore.engine.dsl.registerDriver

@RiderModule
object ArcleDriver {
    init {
        registerDriver("arcle_driver") {
            series("kuuga")
            gimmickSlots = 4
            defaultRider = "kuuga_rider"
            mountType = DriverMountType.WAIST
        }
    }
}