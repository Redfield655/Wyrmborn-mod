package com.wyrmborn.client;

import com.wyrmborn.DragonData;
import com.wyrmborn.WyrmbornMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

/** Laufzeit-Events auf dem Game-Event-Bus (nur Client). */
@EventBusSubscriber(modid = WyrmbornMod.MODID, value = Dist.CLIENT)
public final class ClientGameEvents {

    /** Drachen werden von unserem eigenen Renderer gezeichnet, das Spielermodell entfaellt. */
    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        if (!(player instanceof AbstractClientPlayer clientPlayer) || clientPlayer.isSpectator()) {
            return;
        }
        DragonData data = DragonData.peek(clientPlayer);
        if (data == null || !data.dragon) {
            return;
        }
        event.setCanceled(true);
        if (clientPlayer.isInvisible()) {
            return;
        }
        DragonRenderer.render(clientPlayer, data, event.getPartialTick(), event.getPoseStack(),
                event.getMultiBufferSource(), event.getPackedLight());
    }

    /** Ego-Perspektive: keine Menschenhand zeigen. */
    @SubscribeEvent
    public static void onRenderArm(RenderArmEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        DragonData data = DragonData.peek(player);
        if (data != null && data.dragon) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onMovementInput(MovementInputUpdateEvent event) {
        DragonFlightController.onInput(event);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            DragonAnimState.clear();
            DragonFlightController.reset();
            return;
        }
        DragonFlightController.clientTick(mc, mc.player);
        if (!mc.isPaused()) {
            DragonAnimState.tickAll(mc);
        }
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        DragonAnimState.clear();
        DragonFlightController.reset();
    }

    private ClientGameEvents() {}
}
