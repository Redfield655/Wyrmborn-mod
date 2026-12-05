package com.wyrmborn.network;

import com.wyrmborn.DragonData;
import com.wyrmborn.DragonLogic;
import com.wyrmborn.WyrmbornMod;
import com.wyrmborn.client.ClientPayloadHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = WyrmbornMod.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class ModNetwork {

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(SyncDragonPayload.TYPE, SyncDragonPayload.STREAM_CODEC, ClientPayloadHandler::handleSync);
        registrar.playToServer(ActionPayload.TYPE, ActionPayload.STREAM_CODEC, ModNetwork::handleAction);
        registrar.playToServer(SetColorsPayload.TYPE, SetColorsPayload.STREAM_CODEC, ModNetwork::handleColors);
    }

    private static void handleAction(ActionPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) {
            return;
        }
        if (payload.action() == ActionPayload.TOGGLE_FORM) {
            DragonData data = DragonData.of(player);
            if (!data.unlocked) {
                player.displayClientMessage(Component.translatable("message.wyrmborn.locked"), true);
                return;
            }
            DragonLogic.setDragon(player, !data.dragon);
        }
    }

    private static void handleColors(SetColorsPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) {
            return;
        }
        DragonData data = DragonData.of(player);
        if (!data.unlocked) {
            return;
        }
        data.body = payload.body() & 0xFFFFFF;
        data.belly = payload.belly() & 0xFFFFFF;
        data.membrane = payload.membrane() & 0xFFFFFF;
        data.eyes = payload.eyes() & 0xFFFFFF;
        DragonLogic.syncToAll(player);
    }

    private ModNetwork() {}
}
