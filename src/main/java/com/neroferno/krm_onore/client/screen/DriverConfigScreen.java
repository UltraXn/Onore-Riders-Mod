package com.neroferno.krm_onore.client.screen;

import com.neroferno.krm_onore.attachment.RiderPlayerData;
import com.neroferno.krm_onore.engine.api.DriverDefinition;
import com.neroferno.krm_onore.engine.api.RiderDefinition;
import com.neroferno.krm_onore.engine.api.RiderForm;
import com.neroferno.krm_onore.engine.item.DriverItem;
import com.neroferno.krm_onore.engine.item.GimmickItem;
import com.neroferno.krm_onore.engine.registry.RiderEngineRegistry;
import com.neroferno.krm_onore.network.RiderPayloads;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class DriverConfigScreen extends Screen {

    private final DriverItem driverItem;
    private final Set<ResourceLocation> unlockedGimmicks = new LinkedHashSet<>();
    private final List<ResourceLocation> shortcuts = new ArrayList<>(Collections.nCopies(6, RiderPlayerData.EMPTY_SHORTCUT));
    private final List<GimmickItem> seriesGimmicks = new ArrayList<>();

    public DriverConfigScreen(ItemStack driverStack) {
        super(Component.translatable("gui.krm_revo.driver_config.title"));
        this.driverItem = (DriverItem) driverStack.getItem();

        this.unlockedGimmicks.addAll(driverItem.getUnlockedGimmicks(driverStack));

        List<ResourceLocation> saved = driverItem.getFormShortcuts(driverStack);
        for (int i = 0; i < Math.min(6, saved.size()); i++) {
            this.shortcuts.set(i, saved.get(i));
        }

        DriverDefinition def = RiderEngineRegistry.getDriverDefinition(driverItem.getDriverId());
        if (def != null) {
            if (saved.isEmpty()) {
                RiderDefinition defaultRider = RiderEngineRegistry.getRider(def.getDefaultRiderId());
                if (defaultRider != null) {
                    this.shortcuts.set(0, defaultRider.getRootForm().getId());
                }
            }
            this.seriesGimmicks.addAll(RiderEngineRegistry.getGimmicksForSeries(def.getSeriesId()));
        }
    }

    @Override
    protected void init() {
        clearWidgets();

        int centerX = this.width / 2;
        int startY = 42;

        for (int i = 0; i < seriesGimmicks.size(); i++) {
            GimmickItem gimmick = seriesGimmicks.get(i);
            ResourceLocation gid = gimmick.getGimmickId();
            boolean active = unlockedGimmicks.contains(gid);

            String itemKey = "item." + gid.getNamespace() + "." + gid.getPath();
            MutableComponent gimmickName = Component.translatableWithFallback(itemKey, gid.getPath());

            Component label = Component.literal(active ? "[ON] " : "[OFF] ")
                    .append(gimmickName)
                    .withStyle(active ? ChatFormatting.GREEN : ChatFormatting.GRAY);

            addRenderableWidget(Button.builder(label, btn -> {
                if (unlockedGimmicks.contains(gid)) {
                    unlockedGimmicks.remove(gid);
                } else {
                    unlockedGimmicks.add(gid);
                }
                sanitizeShortcuts();
                init();
            }).bounds(centerX - 185, startY + (i * 22), 175, 20).build());


        }

        List<RiderForm> availableForms = getCurrentlyUnlockedForms();
        for (int slot = 0; slot < 6; slot++) {
            final int slotIdx = slot;
            ResourceLocation assigned = shortcuts.get(slotIdx);

            Component formLabel;
            if (assigned.equals(RiderPlayerData.EMPTY_SHORTCUT)) {
                formLabel = Component.translatable("gui.krm_revo.driver_config.empty_slot");
            } else {
                String formKey = "form." + assigned.getNamespace() + "." + assigned.getPath();
                formLabel = Component.translatableWithFallback(formKey, assigned.getPath());
            }

            addRenderableWidget(Button.builder(
                    Component.translatable("gui.krm_revo.driver_config.slot_entry", slotIdx + 1, formLabel),
                    btn -> {
                        cycleShortcutSlot(slotIdx, availableForms);
                        init();
                    }
            ).bounds(centerX + 10, startY + (slot * 22), 175, 20).build());
        }

        addRenderableWidget(Button.builder(Component.translatable("gui.krm_revo.driver_config.save"), btn -> {
            PacketDistributor.sendToServer(new RiderPayloads.UpdateDriverConfigPayload(
                    new ArrayList<>(unlockedGimmicks),
                    new ArrayList<>(shortcuts)
            ));
            onClose();
        }).bounds(centerX - 155, startY + 145, 145, 20).build());

        addRenderableWidget(Button.builder(Component.translatable("gui.krm_revo.driver_config.unequip"), btn -> {
            PacketDistributor.sendToServer(new RiderPayloads.UnequipDriverPayload());
            onClose();
        }).bounds(centerX + 10, startY + 145, 145, 20).build());
    }

    private List<RiderForm> getCurrentlyUnlockedForms() {
        List<RiderForm> result = new ArrayList<>();
        for (RiderDefinition rider : RiderEngineRegistry.getAllRiders()) {
            if (!rider.getDriverId().equals(driverItem.getDriverId())) continue;
            for (RiderForm form : rider.getForms()) {
                if (form.getRequiredGimmicks().isEmpty() || unlockedGimmicks.containsAll(form.getRequiredGimmicks())) {
                    result.add(form);
                }
            }
        }
        return result;
    }

    private void cycleShortcutSlot(int slotIdx, List<RiderForm> availableForms) {
        List<ResourceLocation> options = new ArrayList<>();
        if (slotIdx > 0) {
            options.add(RiderPlayerData.EMPTY_SHORTCUT);
        }
        for (RiderForm form : availableForms) {
            options.add(form.getId());
        }
        if (options.isEmpty()) return;

        ResourceLocation current = shortcuts.get(slotIdx);
        int idx = options.indexOf(current);
        ResourceLocation next = options.get((idx + 1) % options.size());
        shortcuts.set(slotIdx, next);
    }

    private void sanitizeShortcuts() {
        Set<ResourceLocation> validIds = new LinkedHashSet<>();
        for (RiderForm f : getCurrentlyUnlockedForms()) {
            validIds.add(f.getId());
        }
        for (int i = 0; i < 6; i++) {
            ResourceLocation id = shortcuts.get(i);
            if (!id.equals(RiderPlayerData.EMPTY_SHORTCUT) && !validIds.contains(id)) {
                shortcuts.set(i, i == 0 && !validIds.isEmpty()
                        ? validIds.iterator().next()
                        : RiderPlayerData.EMPTY_SHORTCUT);
            }
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);

        int centerX = this.width / 2;
        graphics.drawCenteredString(this.font, this.title, centerX, 15, 0xFFFFFF);
        graphics.drawString(this.font, Component.translatable("gui.krm_revo.driver_config.gimmicks"), centerX - 185, 30, 0xAAAAAA);
        graphics.drawString(this.font, Component.translatable("gui.krm_revo.driver_config.shortcuts"), centerX + 10, 30, 0xAAAAAA);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}