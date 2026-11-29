package com.neroferno.krm_onore.network;

import com.neroferno.krm_onore.KRMRevoMod;
import com.neroferno.krm_onore.attachment.ModAttachments;
import com.neroferno.krm_onore.attachment.RiderPlayerData;
import com.neroferno.krm_onore.engine.item.DriverItem;
import com.neroferno.krm_onore.transform.TransformationManager;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.List;
import java.util.Optional;

public final class RiderPayloads {

    private RiderPayloads() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToServer(
                ToggleTransformPayload.TYPE,
                ToggleTransformPayload.STREAM_CODEC,
                RiderPayloads::handleToggleTransform
        );

        registrar.playToServer(
                SwitchShortcutFormPayload.TYPE,
                SwitchShortcutFormPayload.STREAM_CODEC,
                RiderPayloads::handleSwitchShortcut
        );
        registrar.playToServer(
                UnequipDriverPayload.TYPE,
                UnequipDriverPayload.STREAM_CODEC,
                RiderPayloads::handleUnequipDriver
        );

        registrar.playToServer(
                UpdateDriverConfigPayload.TYPE,
                UpdateDriverConfigPayload.STREAM_CODEC,
                RiderPayloads::handleUpdateDriverConfig
        );

        registrar.playToClient(
                SyncRiderStatePayload.TYPE,
                SyncRiderStatePayload.STREAM_CODEC,
                RiderPayloads::handleSyncRiderState
        );
    }

    public record ToggleTransformPayload() implements CustomPacketPayload {
        public static final Type<ToggleTransformPayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(KRMRevoMod.MODID, "toggle_transform"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ToggleTransformPayload> STREAM_CODEC =
                StreamCodec.unit(new ToggleTransformPayload());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    private static void handleToggleTransform(ToggleTransformPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer serverPlayer) {
                TransformationManager.toggleTransform(serverPlayer);
            }
        });
    }

    public record SwitchShortcutFormPayload(int slotIndex) implements CustomPacketPayload {
        public static final Type<SwitchShortcutFormPayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(KRMRevoMod.MODID, "switch_shortcut"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SwitchShortcutFormPayload> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.VAR_INT, SwitchShortcutFormPayload::slotIndex,
                        SwitchShortcutFormPayload::new
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    private static void handleSwitchShortcut(SwitchShortcutFormPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer serverPlayer) {
                TransformationManager.switchToShortcut(serverPlayer, payload.slotIndex());
            }
        });
    }

    public record UpdateDriverConfigPayload(
            List<ResourceLocation> unlockedGimmicks,
            List<ResourceLocation> shortcuts
    ) implements CustomPacketPayload {
        public static final Type<UpdateDriverConfigPayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(KRMRevoMod.MODID, "update_driver_config"));
        public static final StreamCodec<RegistryFriendlyByteBuf, UpdateDriverConfigPayload> STREAM_CODEC =
                StreamCodec.composite(
                        ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()), UpdateDriverConfigPayload::unlockedGimmicks,
                        ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()), UpdateDriverConfigPayload::shortcuts,
                        UpdateDriverConfigPayload::new
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    private static void handleUpdateDriverConfig(UpdateDriverConfigPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer serverPlayer)) return;
            RiderPlayerData data = ModAttachments.get(serverPlayer);
            ItemStack driverStack = data.getDriverStack();
            if (!(driverStack.getItem() instanceof DriverItem driverItem)) return;

            driverItem.setUnlockedGimmicks(driverStack, payload.unlockedGimmicks());
            driverItem.setFormShortcuts(driverStack, payload.shortcuts());
            TransformationManager.syncPlayerData(serverPlayer);
        });
    }

    public record SyncRiderStatePayload(
            int entityId,
            boolean transformed,
            Optional<ResourceLocation> riderId,
            Optional<ResourceLocation> formId,
            ItemStack driverStack
    ) implements CustomPacketPayload {
        public static final Type<SyncRiderStatePayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(KRMRevoMod.MODID, "sync_rider_state"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SyncRiderStatePayload> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.VAR_INT, SyncRiderStatePayload::entityId,
                        ByteBufCodecs.BOOL, SyncRiderStatePayload::transformed,
                        ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), SyncRiderStatePayload::riderId,
                        ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), SyncRiderStatePayload::formId,
                        ItemStack.OPTIONAL_STREAM_CODEC, SyncRiderStatePayload::driverStack,
                        SyncRiderStatePayload::new
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    private static void handleSyncRiderState(SyncRiderStatePayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (Minecraft.getInstance().level == null) return;
            Entity entity = Minecraft.getInstance().level.getEntity(payload.entityId());
            if (entity instanceof Player player) {
                RiderPlayerData data = ModAttachments.get(player);
                data.setDriverStackDirect(payload.driverStack());
                data.setTransformState(
                        payload.transformed(),
                        payload.riderId().orElse(null),
                        payload.formId().orElse(null)
                );
            }
        });
    }

    public record UnequipDriverPayload() implements CustomPacketPayload {
        public static final Type<UnequipDriverPayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(KRMRevoMod.MODID, "unequip_driver"));
        public static final StreamCodec<RegistryFriendlyByteBuf, UnequipDriverPayload> STREAM_CODEC =
                StreamCodec.unit(new UnequipDriverPayload());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    private static void handleUnequipDriver(UnequipDriverPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer serverPlayer)) return;
            RiderPlayerData data = ModAttachments.get(serverPlayer);
            ItemStack current = data.getDriverStack();
            if (current.isEmpty()) return;

            ItemStack toReturn = current.copy();
            data.getDriverContainer().setItem(0, ItemStack.EMPTY);

            if (!serverPlayer.getAbilities().instabuild) {
                if (!serverPlayer.getInventory().add(toReturn)) {
                    serverPlayer.drop(toReturn, false);
                }
            }

            serverPlayer.inventoryMenu.broadcastChanges();
        });
    }
}