package com.neroferno.krm_onore.seasons.showa.ichigo

import com.neroferno.krm_onore.engine.api.RiderModule
import com.neroferno.krm_onore.engine.dsl.registerGimmicks

@RiderModule
object IchigoGimmicks {
    init {
        registerGimmicks(series = "ichigo") {
            gimmick("sakurajima_emblem")
            gimmick("shingou_converter")
        }
    }
}