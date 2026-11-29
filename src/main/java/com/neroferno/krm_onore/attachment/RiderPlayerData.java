package com.neroferno.krm_onore.attachment;

import com.neroferno.krm_onore.KRMRevoMod;
import com.neroferno.krm_onore.engine.api.DriverDefinition;
import com.neroferno.krm_onore.engine.api.RiderDefinition;
import com.neroferno.krm_onore.engine.item.DriverItem;
import com.neroferno.krm_onore.engine.registry.RiderEngineRegistry;
import com.neroferno.krm_onore.transform.TransformationManager;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.INBTSerializable;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RiderPlayerData implements INBTSerializable<CompoundTag> {

    public static final ResourceLocation EMPTY_SHORTCUT =
            ResourceLocation.fromNamespaceAndPath(KRMRevoMod.MODID, "empty_slot");

    private boolean transformed = false;
    @Nullable private ResourceLocation activeRiderId = null;
    @Nullable private ResourceLocation activeFormId = null;

    @Nullable private Player attachedPlayer;
    private ItemStack lastKnownDriver = ItemStack.EMPTY;
    private boolean suppressChangeCallback = false;

    private final SimpleContainer driverContainer = new SimpleContainer(1) {
        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return slot == 0 && stack.getItem() instanceof DriverItem;
        }

        @Override
        public void setChanged() {
            super.setChanged();
            if (suppressChangeCallback) return;
            ItemStack current = getItem(0);
            if (!ItemStack.isSameItemSameComponents(lastKnownDriver, current)) {
                onDriverChanged(lastKnownDriver, current);
                lastKnownDriver = current.copy();
            }
        }
    };

    public void setSuppressChangeCallback(boolean suppress) {
        this.suppressChangeCallback = suppress;
    }

    public void bindPlayer(Player player) {
        this.attachedPlayer = player;
    }

    public Container getDriverContainer() {
        return driverContainer;
    }

    public ItemStack getDriverStack() {
        return driverContainer.getItem(0);
    }

    public void setDriverStackDirect(ItemStack stack) {
        suppressChangeCallback = true;
        try {
            driverContainer.setItem(0, stack);
            lastKnownDriver = stack.copy();
        } finally {
            suppressChangeCallback = false;
        }
    }

    public boolean isTransformed() {
        return transformed;
    }

    @Nullable
    public ResourceLocation getActiveRiderId() {
        return activeRiderId;
    }

    @Nullable
    public ResourceLocation getActiveFormId() {
        return activeFormId;
    }

    public void setTransformState(boolean transformed, @Nullable ResourceLocation riderId, @Nullable ResourceLocation formId) {
        this.transformed = transformed;
        this.activeRiderId = riderId;
        this.activeFormId = formId;
    }

    public void ensureDefaultShortcuts(ItemStack stack) {
        if (!(stack.getItem() instanceof DriverItem driverItem)) return;
        List<ResourceLocation> current = driverItem.getFormShortcuts(stack);
        if (!current.isEmpty()) return;

        DriverDefinition def = RiderEngineRegistry.getDriverDefinition(driverItem.getDriverId());
        if (def == null) return;

        RiderDefinition defaultRider = RiderEngineRegistry.getRider(def.getDefaultRiderId());
        if (defaultRider == null) return;

        List<ResourceLocation> initial = new ArrayList<>(Collections.nCopies(6, EMPTY_SHORTCUT));
        initial.set(0, defaultRider.getRootForm().getId());
        driverItem.setFormShortcuts(stack, initial);
    }

    private void onDriverChanged(ItemStack previous, ItemStack current) {
        if (attachedPlayer instanceof ServerPlayer serverPlayer) {
            if (transformed && (current.isEmpty() || !ItemStack.isSameItem(previous, current))) {
                TransformationManager.detransform(serverPlayer);
            } else {
                TransformationManager.syncPlayerData(serverPlayer);
            }
        }
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        ItemStack stack = getDriverStack();
        if (!stack.isEmpty()) {
            tag.put("DriverStack", stack.saveOptional(provider));
        }
        tag.putBoolean("Transformed", transformed);
        if (activeRiderId != null) {
            tag.putString("ActiveRider", activeRiderId.toString());
        }
        if (activeFormId != null) {
            tag.putString("ActiveForm", activeFormId.toString());
        }
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        ItemStack loaded = tag.contains("DriverStack")
                ? ItemStack.parseOptional(provider, tag.getCompound("DriverStack"))
                : ItemStack.EMPTY;
        setDriverStackDirect(loaded);

        this.transformed = tag.getBoolean("Transformed");
        this.activeRiderId = tag.contains("ActiveRider")
                ? ResourceLocation.parse(tag.getString("ActiveRider"))
                : null;
        this.activeFormId = tag.contains("ActiveForm")
                ? ResourceLocation.parse(tag.getString("ActiveForm"))
                : null;
    }
}
