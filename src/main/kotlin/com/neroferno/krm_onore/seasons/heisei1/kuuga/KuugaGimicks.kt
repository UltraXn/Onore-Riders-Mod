package com.neroferno.krm_onore.content.kuuga

import com.neroferno.krm_onore.engine.api.RiderModule
import com.neroferno.krm_onore.engine.dsl.registerGimmicks

@RiderModule
object KuugaGimmicks {
    init {
        registerGimmicks(series = "kuuga") {
            gimmick("mighty_spirit")
            gimmick("dragon_rod")
            gimmick("pegasus_bowgun")
            gimmick("titan_sword")
        }
    }
}