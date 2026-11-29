package com.neroferno.krm_onore.transform;

import com.neroferno.krm_onore.KRMRevoMod;
import com.neroferno.krm_onore.attachment.ModAttachments;
import com.neroferno.krm_onore.attachment.RiderPlayerData;
import com.neroferno.krm_onore.engine.api.RiderDefinition;
import com.neroferno.krm_onore.engine.api.RiderForm;
import com.neroferno.krm_onore.engine.item.DriverItem;
import com.neroferno.krm_onore.engine.registry.FormResolver;
import com.neroferno.krm_onore.engine.registry.ResolvedTransformation;
import com.neroferno.krm_onore.engine.registry.RiderEngineRegistry;
import com.neroferno.krm_onore.network.RiderPayloads;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Optional;

public final class TransformationManager {

    private static final ResourceLocation MOD_MAX_HP = id("form_max_hp");
    private static final ResourceLocation MOD_ATTACK_DAMAGE = id("form_attack_damage");
    private static final ResourceLocation MOD_ARMOR = id("form_armor");
    private static final ResourceLocation MOD_ARMOR_TOUGHNESS = id("form_armor_toughness");
    private static final ResourceLocation MOD_MOVEMENT_SPEED = id("form_movement_speed");
    private static final ResourceLocation MOD_SAFE_FALL = id("form_safe_fall");

    private TransformationManager() {}

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(KRMRevoMod.MODID, path);
    }

    public static void toggleTransform(ServerPlayer player) {
        RiderPlayerData data = ModAttachments.get(player);
        ItemStack driverStack = data.getDriverStack();

        if (!(driverStack.getItem() instanceof DriverItem driverItem)) {
            if (data.isTransformed()) {
                detransform(player);
            } else {
                player.displayClientMessage(Component.translatable("message.krm_revo.no_driver"), true);
            }
            return;
        }

        if (data.isTransformed()) {
            detransform(player);
            return;
        }

        data.ensureDefaultShortcuts(driverStack);
        List<ResourceLocation> shortcuts = driverItem.getFormShortcuts(driverStack);

        ResolvedTransformation target = null;
        if (!shortcuts.isEmpty() && !shortcuts.getFirst().equals(RiderPlayerData.EMPTY_SHORTCUT)) {
            target = findFormById(driverItem.getDriverId(), shortcuts.getFirst());
        }
        if (target == null) {
            target = FormResolver.resolve(driverItem.getDriverId(), driverItem.getUnlockedGimmicks(driverStack));
        }
        if (target == null) return;

        if (!isFormUnlocked(driverItem, driverStack, target.getForm())) {
            player.displayClientMessage(Component.translatable("message.krm_revo.form_locked"), true);
            return;
        }

        applyTransformation(player, target.getRider(), target.getForm());
    }

    public static void switchToShortcut(ServerPlayer player, int slotIndex) {
        if (slotIndex < 0 || slotIndex >= 6) return;

        RiderPlayerData data = ModAttachments.get(player);
        if (!data.isTransformed()) return;

        ItemStack driverStack = data.getDriverStack();
        if (!(driverStack.getItem() instanceof DriverItem driverItem)) return;

        List<ResourceLocation> shortcuts = driverItem.getFormShortcuts(driverStack);
        if (slotIndex >= shortcuts.size()) return;

        ResourceLocation formId = shortcuts.get(slotIndex);
        if (formId.equals(RiderPlayerData.EMPTY_SHORTCUT)) return;

        ResolvedTransformation target = findFormById(driverItem.getDriverId(), formId);
        if (target == null) return;

        if (!isFormUnlocked(driverItem, driverStack, target.getForm())) {
            player.displayClientMessage(Component.translatable("message.krm_revo.form_locked"), true);
            return;
        }

        if (target.getForm().getId().equals(data.getActiveFormId())) return;

        applyTransformation(player, target.getRider(), target.getForm());
    }

    public static void applyTransformation(ServerPlayer player, RiderDefinition rider, RiderForm form) {
        float oldMaxHp = player.getMaxHealth();

        removeFormModifiers(player);

        applyModifier(player, Attributes.MAX_HEALTH, MOD_MAX_HP, form.getMaxHpBonus(), AttributeModifier.Operation.ADD_VALUE);
        if (form.getAttackDamage() > 0.0) {
            double flatAttackBonus = form.getAttackDamage() - 1.0;
            applyModifier(player, Attributes.ATTACK_DAMAGE, MOD_ATTACK_DAMAGE, flatAttackBonus, AttributeModifier.Operation.ADD_VALUE);
        }
        applyModifier(player, Attributes.ARMOR, MOD_ARMOR, form.getArmor(), AttributeModifier.Operation.ADD_VALUE);
        applyModifier(player, Attributes.ARMOR_TOUGHNESS, MOD_ARMOR_TOUGHNESS, form.getArmorToughness(), AttributeModifier.Operation.ADD_VALUE);
        applyModifier(player, Attributes.MOVEMENT_SPEED, MOD_MOVEMENT_SPEED, form.getMovementSpeedMultiplier() - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        applyModifier(player, Attributes.SAFE_FALL_DISTANCE, MOD_SAFE_FALL, form.getSafeFallDistanceBonus(), AttributeModifier.Operation.ADD_VALUE);

        RiderPlayerData data = ModAttachments.get(player);
        data.setTransformState(true, rider.getId(), form.getId());

        float newMaxHp = player.getMaxHealth();
        if (newMaxHp > oldMaxHp) {
            player.heal(newMaxHp - oldMaxHp);
        } else if (player.getHealth() > newMaxHp) {
            player.setHealth(newMaxHp);
        }

        syncPlayerData(player);

        String formKey = "form." + form.getId().getNamespace() + "." + form.getId().getPath();
        Component formLabel = Component.translatableWithFallback(formKey, form.getId().getPath())
                .withStyle(ChatFormatting.GOLD);
        player.displayClientMessage(
                Component.translatable("message.krm_revo.transformed", formLabel).withStyle(ChatFormatting.GREEN),
                false
        );
    }

    public static void detransform(ServerPlayer player) {
        RiderPlayerData data = ModAttachments.get(player);
        boolean wasTransformed = data.isTransformed();

        removeFormModifiers(player);

        float newMaxHp = player.getMaxHealth();
        if (player.getHealth() > newMaxHp) {
            player.setHealth(newMaxHp);
        }

        data.setTransformState(false, null, null);
        syncPlayerData(player);

        if (wasTransformed) {
            player.displayClientMessage(
                    Component.translatable("message.krm_revo.detransformed").withStyle(ChatFormatting.YELLOW),
                    false
            );
        }
    }

    public static boolean isFormUnlocked(DriverItem driverItem, ItemStack driverStack, RiderForm form) {
        if (form.getRequiredGimmicks().isEmpty()) return true;
        return driverItem.getUnlockedGimmicks(driverStack).containsAll(form.getRequiredGimmicks());
    }

    public static ResolvedTransformation findFormById(ResourceLocation driverId, ResourceLocation formId) {
        for (RiderDefinition rider : RiderEngineRegistry.getAllRiders()) {
            if (!rider.getDriverId().equals(driverId)) continue;
            for (RiderForm form : rider.getForms()) {
                if (form.getId().equals(formId)) {
                    return new ResolvedTransformation(rider, form);
                }
            }
        }
        return null;
    }

    public static void syncPlayerData(ServerPlayer player) {
        RiderPlayerData data = ModAttachments.get(player);
        RiderPayloads.SyncRiderStatePayload payload = new RiderPayloads.SyncRiderStatePayload(
                player.getId(),
                data.isTransformed(),
                Optional.ofNullable(data.getActiveRiderId()),
                Optional.ofNullable(data.getActiveFormId()),
                data.getDriverStack().copy()
        );
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, payload);
    }

    private static void applyModifier(ServerPlayer player, Holder<Attribute> attribute, ResourceLocation modifierId, double amount, AttributeModifier.Operation op) {
        if (Math.abs(amount) < 1e-6) return;
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance != null) {
            instance.addPermanentModifier(new AttributeModifier(modifierId, amount, op));
        }
    }

    private static void removeFormModifiers(ServerPlayer player) {
        removeModifier(player, Attributes.MAX_HEALTH, MOD_MAX_HP);
        removeModifier(player, Attributes.ATTACK_DAMAGE, MOD_ATTACK_DAMAGE);
        removeModifier(player, Attributes.ARMOR, MOD_ARMOR);
        removeModifier(player, Attributes.ARMOR_TOUGHNESS, MOD_ARMOR_TOUGHNESS);
        removeModifier(player, Attributes.MOVEMENT_SPEED, MOD_MOVEMENT_SPEED);
        removeModifier(player, Attributes.SAFE_FALL_DISTANCE, MOD_SAFE_FALL);
    }

    private static void removeModifier(ServerPlayer player, Holder<Attribute> attribute, ResourceLocation modifierId) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance != null) {
            instance.removeModifier(modifierId);
        }
    }

}