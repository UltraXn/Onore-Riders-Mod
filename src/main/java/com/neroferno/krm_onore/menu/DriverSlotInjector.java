package com.neroferno.krm_onore.menu;

import com.neroferno.krm_onore.attachment.ModAttachments;
import com.neroferno.krm_onore.attachment.RiderPlayerData;
import com.neroferno.krm_onore.engine.item.DriverItem;
import com.neroferno.krm_onore.transform.TransformationManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class DriverSlotInjector {

    public static final int SLOT_X = 77;
    public static final int SLOT_Y = 44;

    private DriverSlotInjector() {}

    public static Slot createSlot(Player owner) {
        Container delegate = new Container() {
            private Container current() {
                return ModAttachments.get(owner).getDriverContainer();
            }
            @Override public int getContainerSize() { return 1; }
            @Override public boolean isEmpty() { return current().isEmpty(); }
            @Override public ItemStack getItem(int slot) { return current().getItem(slot); }
            @Override public ItemStack removeItem(int slot, int amount) {
                return current().removeItem(slot, amount);
            }
            @Override public ItemStack removeItemNoUpdate(int slot) {
                return current().removeItemNoUpdate(slot);
            }
            @Override public void setItem(int slot, ItemStack stack) {
                current().setItem(slot, stack);
            }
            @Override public void setChanged() { current().setChanged(); }
            @Override public boolean stillValid(Player p) { return true; }
            @Override public void clearContent() { current().clearContent(); }
            @Override public int getMaxStackSize() { return 1; }
            @Override public boolean canPlaceItem(int slot, ItemStack stack) {
                return slot == 0 && stack.getItem() instanceof DriverItem;
            }
        };

        return new Slot(delegate, 0, SLOT_X, SLOT_Y) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.getItem() instanceof DriverItem;
            }

            @Override
            public int getMaxStackSize() { return 1; }

            @Override
            public ItemStack remove(int amount) {
                RiderPlayerData data = ModAttachments.get(owner);
                data.setSuppressChangeCallback(true);
                try {
                    return super.remove(amount);
                } finally {
                    data.setSuppressChangeCallback(false);
                }
            }

            @Override
            public void onTake(@NotNull Player player, @NotNull ItemStack stack) {
                if (player instanceof ServerPlayer sp) {
                    RiderPlayerData data = ModAttachments.get(sp);
                    if (data.isTransformed()) {
                        TransformationManager.detransform(sp);
                    } else {
                        TransformationManager.syncPlayerData(sp);
                    }
                }
            }
        };
    }
}