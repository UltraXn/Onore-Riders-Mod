package com.neroferno.krm_onore.attachment;

import com.neroferno.krm_onore.KRMRevoMod;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {

    public static final DeferredRegister<AttachmentType<?>> REGISTER =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, KRMRevoMod.MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<RiderPlayerData>> RIDER_DATA =
            REGISTER.register("rider_data", () -> AttachmentType.serializable(RiderPlayerData::new).build());

    private ModAttachments() {}

    public static RiderPlayerData get(Player player) {
        RiderPlayerData data = player.getData(RIDER_DATA);
        data.bindPlayer(player);
        return data;
    }

    public static void register(IEventBus modEventBus) {
        REGISTER.register(modEventBus);
    }
}