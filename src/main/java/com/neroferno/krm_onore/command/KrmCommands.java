package com.neroferno.krm_onore.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.neroferno.krm_onore.engine.api.RiderDefinition;
import com.neroferno.krm_onore.engine.api.RiderForm;
import com.neroferno.krm_onore.engine.registry.RiderEngineRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.GameRules;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Collection;
import java.util.List;
import java.util.Locale;

public final class KrmCommands {

    private KrmCommands() {}

    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("krm")
                .then(Commands.literal("forms")
                        .executes(ctx -> listRegisteredForms(ctx.getSource()))
                )
                .then(Commands.literal("keepDriver")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.argument("enabled", BoolArgumentType.bool())
                                .executes(ctx -> setKeepDriverRule(ctx.getSource(), BoolArgumentType.getBool(ctx, "enabled")))
                        )
                )
        );
    }

    private static int setKeepDriverRule(CommandSourceStack source, boolean value) {
        GameRules.BooleanValue rule = source.getServer().getGameRules().getRule(ModGameRules.KEEP_RIDER_DRIVER);
        rule.set(value, source.getServer());
        source.sendSuccess(() -> Component.translatable("command.krm_revo.keep_driver", String.valueOf(value)), true);
        return 1;
    }

    private static int listRegisteredForms(CommandSourceStack source) {
        Collection<RiderDefinition> riders = RiderEngineRegistry.getAllRiders();

        if (riders.isEmpty()) {
            source.sendFailure(Component.translatable("command.krm_revo.forms.empty"));
            return 0;
        }

        source.sendSuccess(() -> Component.translatable("command.krm_revo.forms.header")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);

        for (RiderDefinition rider : riders) {
            Component riderName = translateId("rider", rider.getId());
            Component driverName = translateId("item", rider.getDriverId());
            Component seriesName = translateId("series", rider.getSeriesId());

            source.sendSuccess(() -> Component.translatable(
                    "command.krm_revo.forms.rider_info",
                    riderName,
                    driverName,
                    seriesName
            ).withStyle(ChatFormatting.AQUA), false);

            List<RiderForm> forms = rider.getForms();
            for (int i = 0; i < forms.size(); i++) {
                RiderForm form = forms.get(i);

                Component indexTag = (i == 0)
                        ? Component.translatable("command.krm_revo.forms.tag.root")
                        : Component.translatable("command.krm_revo.forms.tag.index", i);

                Component formLabel = translateId("form", form.getId());
                Component gimmicksLabel = formatGimmicks(form.getRequiredGimmicks());

                Component entryLine = Component.translatable(
                        "command.krm_revo.forms.entry",
                        indexTag,
                        formLabel,
                        form.getCategory().name(),
                        String.format(Locale.ROOT, "%.1f", form.getMaxHpBonus()),
                        String.format(Locale.ROOT, "%.1f", form.getAttackDamage()),
                        String.format(Locale.ROOT, "%.1f", form.getArmor()),
                        String.format(Locale.ROOT, "%.2f", form.getMovementSpeedMultiplier()),
                        gimmicksLabel
                ).withStyle(ChatFormatting.GRAY);

                source.sendSuccess(() -> entryLine, false);
            }
        }

        return riders.size();
    }

    private static Component formatGimmicks(List<ResourceLocation> gimmicks) {
        if (gimmicks.isEmpty()) {
            return Component.literal("[]");
        }
        MutableComponent list = Component.literal("[");
        for (int i = 0; i < gimmicks.size(); i++) {
            if (i > 0) {
                list.append(", ");
            }
            list.append(translateId("item", gimmicks.get(i)));
        }
        list.append("]");
        return list;
    }

    private static Component translateId(String prefix, ResourceLocation id) {
        String key = prefix + "." + id.getNamespace() + "." + id.getPath();
        return Component.translatableWithFallback(key, id.getPath());
    }
}