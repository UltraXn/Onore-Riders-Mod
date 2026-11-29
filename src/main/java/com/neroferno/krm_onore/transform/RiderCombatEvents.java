package com.neroferno.krm_onore.transform;

import com.neroferno.krm_onore.attachment.ModAttachments;
import com.neroferno.krm_onore.attachment.RiderPlayerData;
import com.neroferno.krm_onore.command.ModGameRules;
import com.neroferno.krm_onore.engine.item.DriverItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class RiderCombatEvents {

    private RiderCombatEvents() {}

    public static void register(IEventBus forgeEventBus) {
        forgeEventBus.addListener(RiderCombatEvents::onLivingIncomingDamage);
        forgeEventBus.addListener(RiderCombatEvents::onRightClickItem);
        forgeEventBus.addListener(RiderCombatEvents::onLivingDrops);
        forgeEventBus.addListener(RiderCombatEvents::onPlayerClone);
        forgeEventBus.addListener(RiderCombatEvents::onPlayerLoggedIn);
        forgeEventBus.addListener(RiderCombatEvents::onPlayerChangedDimension);
        forgeEventBus.addListener(RiderCombatEvents::onStartTracking);
        forgeEventBus.addListener(RiderCombatEvents::onPlayerRespawn);
        forgeEventBus.addListener(RiderCombatEvents::onPlayerChangeGameMode);
    }

    private static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        RiderPlayerData data = ModAttachments.get(player);
        if (!data.isTransformed() || event.getAmount() <= 0.0f) return;

        float halfDamage = event.getAmount() * 0.5f;
        event.setAmount(halfDamage);
        onEnergyDamageAbsorbed(player, halfDamage);
    }

    /**
     * Gancho preparado para la Etapa 3: recibe la mitad exacta del daño mitigado
     * para descontarla de la barra de energía del Rider.
     */
    private static void onEnergyDamageAbsorbed(ServerPlayer player, float absorbedDamage) {
    }

    private static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        ItemStack held = event.getItemStack();
        if (!(held.getItem() instanceof DriverItem)) return;

        RiderPlayerData data = ModAttachments.get(event.getEntity());
        ItemStack currentDriver = data.getDriverStack();

        if (!currentDriver.isEmpty() && ItemStack.isSameItemSameComponents(currentDriver, held)) {
            return;
        }

        if (!event.getLevel().isClientSide()) {
            ItemStack newDriver = held.copyWithCount(1);
            boolean isCreative = event.getEntity().getAbilities().instabuild;

            if (!isCreative) {
                held.shrink(1);
                if (!currentDriver.isEmpty()) {
                    if (held.isEmpty()) {
                        event.getEntity().setItemInHand(event.getHand(), currentDriver);
                    } else {
                        event.getEntity().getInventory().placeItemBackInInventory(currentDriver);
                    }
                }
            }

            data.getDriverContainer().setItem(0, newDriver);
        }

        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide()));
        event.setCanceled(true);
    }

    private static void onLivingDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        RiderPlayerData data = ModAttachments.get(player);
        ItemStack driver = data.getDriverStack();
        if (driver.isEmpty()) return;

        boolean keepDriver = player.serverLevel().getGameRules().getBoolean(ModGameRules.KEEP_RIDER_DRIVER);
        if (!keepDriver) {
            event.getDrops().add(new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), driver.copy()));
            data.setDriverStackDirect(ItemStack.EMPTY);
        }
    }

    private static void onPlayerClone(PlayerEvent.Clone event) {
        RiderPlayerData oldData = ModAttachments.get(event.getOriginal());
        RiderPlayerData newData = ModAttachments.get(event.getEntity());

        newData.setDriverStackDirect(oldData.getDriverStack().copy());
        if (event.isWasDeath()) {
            newData.setTransformState(false, null, null);
        } else {
            newData.setTransformState(oldData.isTransformed(), oldData.getActiveRiderId(), oldData.getActiveFormId());
        }
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            RiderPlayerData data = ModAttachments.get(serverPlayer);
            if (data.isTransformed()) {
                TransformationManager.detransform(serverPlayer);
            } else {
                TransformationManager.syncPlayerData(serverPlayer);
            }
        }
    }

    private static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            TransformationManager.syncPlayerData(serverPlayer);
        }
    }

    private static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer targetPlayer) {
            TransformationManager.syncPlayerData(targetPlayer);
        }
    }

    private static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            TransformationManager.syncPlayerData(serverPlayer);
        }
    }

    private static void onPlayerChangeGameMode(PlayerEvent.PlayerChangeGameModeEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            TransformationManager.syncPlayerData(serverPlayer);
        }
    }
}