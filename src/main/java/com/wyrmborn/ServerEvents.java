package com.wyrmborn;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = WyrmbornMod.MODID)
public final class ServerEvents {

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.hasData(ModAttachments.DRAGON)) {
            return;
        }
        DragonData data = DragonData.of(player);

        if (!data.dragon) {
            if (data.appliedDragon || data.flightGranted) {
                DragonLogic.refresh(player, data);
            }
            return;
        }

        // Altern: nur in Drachenform
        data.ageRemainder += WyrmbornConfig.AGE_SPEED.get();
        int add = (int) data.ageRemainder;
        if (add > 0) {
            data.ageRemainder -= add;
            data.age = (int) Math.min((long) data.age + add, Integer.MAX_VALUE / 2);
        }

        DragonStage stage = data.stage();
        if (data.appliedStage != stage || !data.appliedDragon) {
            DragonStage old = data.appliedStage;
            DragonLogic.refresh(player, data);
            if (old != null && stage.ordinal() > old.ordinal()) {
                player.displayClientMessage(Component.translatable("message.wyrmborn.stage_up", stage.displayName()), true);
            }
            DragonLogic.syncToAll(player);
        } else if (player.tickCount % 20 == 0) {
            DragonLogic.refresh(player, data); // faengt Respawn/Gamemode-Wechsel ab
        }

        boolean flying = player.getAbilities().flying;
        if (flying != data.flying) {
            data.flying = flying;
            DragonLogic.syncToAll(player);
        }
        if (player.tickCount % 200 == 0) {
            DragonLogic.syncSelf(player); // Alter fuer die Anzeige
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.hasData(ModAttachments.DRAGON)) {
            DragonData data = DragonData.of(player);
            data.flying = false;
            DragonLogic.refresh(player, data);
            DragonLogic.syncToAll(player);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.hasData(ModAttachments.DRAGON)) {
            DragonData data = DragonData.of(player);
            data.flying = false;
            DragonLogic.refresh(player, data);
            DragonLogic.syncToAll(player);
        }
    }

    @SubscribeEvent
    public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.hasData(ModAttachments.DRAGON)) {
            DragonLogic.refresh(player, DragonData.of(player));
            DragonLogic.syncToAll(player);
        }
    }

    /** Wer einen Drachen in Sichtweite bekommt, erhaelt dessen Farben und Zustand. */
    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer receiver
                && target.hasData(ModAttachments.DRAGON)) {
            DragonLogic.syncTo(receiver, target);
        }
    }

    private ServerEvents() {}
}
