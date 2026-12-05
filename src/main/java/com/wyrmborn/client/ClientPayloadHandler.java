package com.wyrmborn.client;

import com.wyrmborn.DragonData;
import com.wyrmborn.network.SyncDragonPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Nur Client: uebernimmt den vom Server gesendeten Drachenzustand. */
public final class ClientPayloadHandler {

    public static void handleSync(SyncDragonPayload payload, IPayloadContext context) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Entity entity = mc.level.getEntity(payload.entityId());
        if (entity instanceof Player player) {
            payload.applyTo(DragonData.of(player));
        }
    }

    private ClientPayloadHandler() {}
}
