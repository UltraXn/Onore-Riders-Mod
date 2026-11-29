package com.neroferno.krm_onore.command;

import net.minecraft.world.level.GameRules;

public final class ModGameRules {

    public static GameRules.Key<GameRules.BooleanValue> KEEP_RIDER_DRIVER;

    private ModGameRules() {}

    public static void register() {
        KEEP_RIDER_DRIVER = GameRules.register(
                "keepRiderDriver",
                GameRules.Category.PLAYER,
                GameRules.BooleanValue.create(true)
        );
    }
}