package com.wyrmborn;

import java.util.Arrays;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** /wyrmborn become | human | stage <name> | age <ticks>   (Rechte-Level 2, wirkt auf dich selbst) */
@EventBusSubscriber(modid = WyrmbornMod.MODID)
public final class WyrmbornCommands {

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("wyrmborn")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("become").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    DragonLogic.setDragon(p, true);
                    ctx.getSource().sendSuccess(() -> Component.translatable("command.wyrmborn.become"), false);
                    return 1;
                }))
                .then(Commands.literal("human").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    DragonLogic.setDragon(p, false);
                    ctx.getSource().sendSuccess(() -> Component.translatable("command.wyrmborn.human"), false);
                    return 1;
                }))
                .then(Commands.literal("stage")
                        .then(Commands.argument("stage", StringArgumentType.word())
                                .suggests((c, b) -> {
                                    Arrays.stream(DragonStage.values()).forEach(s -> b.suggest(s.name().toLowerCase()));
                                    return b.buildFuture();
                                })
                                .executes(ctx -> {
                                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                                    DragonStage stage = DragonStage.byName(StringArgumentType.getString(ctx, "stage"));
                                    if (stage == null) {
                                        ctx.getSource().sendFailure(Component.translatable("command.wyrmborn.unknown_stage"));
                                        return 0;
                                    }
                                    DragonLogic.setAge(p, stage.startAge());
                                    ctx.getSource().sendSuccess(() -> Component.translatable("command.wyrmborn.stage", stage.displayName()), false);
                                    return 1;
                                })))
                .then(Commands.literal("age")
                        .then(Commands.argument("ticks", IntegerArgumentType.integer(0))
                                .executes(ctx -> {
                                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                                    int ticks = IntegerArgumentType.getInteger(ctx, "ticks");
                                    DragonLogic.setAge(p, ticks);
                                    ctx.getSource().sendSuccess(() -> Component.translatable("command.wyrmborn.age", ticks), false);
                                    return 1;
                                }))));
    }

    private WyrmbornCommands() {}
}
