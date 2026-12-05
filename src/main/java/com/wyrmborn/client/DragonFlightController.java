package com.wyrmborn.client;

import com.wyrmborn.DragonData;
import com.wyrmborn.WyrmbornConfig;
import com.wyrmborn.network.ActionPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Das Flugsystem des Drachen. Echter, durchgehender Flug (Schweben moeglich), komplett unabhaengig von der Elytra:
 *  - Die Flugerlaubnis kommt vom Server (Abilities.mayfly), dadurch gibt es keinen Fly-Kick und keinen Fallschaden.
 *  - "Fliegen" = Abilities.flying (Doppeltipp Leertaste oder Flugtaste V); Landen beendet den Flug.
 *  - Die Bewegung wird hier selbst berechnet: Maus = Flugrichtung, W/S = Schub vor/zurueck, A/D = seitlich,
 *    Leertaste/Shift = steigen/sinken, Sprinten = Turbo. Ohne Eingabe bremst der Drache sanft ab und schwebt.
 */
public final class DragonFlightController {
    private static int pendingFlight;
    private static boolean wasFlying;

    /** Laeuft in jedem Tick des Spielers direkt nach der Tasteneingabe und noch vor der Vanilla-Bewegung. */
    public static void onInput(MovementInputUpdateEvent event) {
        if (!(event.getEntity() instanceof LocalPlayer player)) {
            return;
        }
        DragonData data = DragonData.peek(player);
        if (data == null || !data.dragon || !player.getAbilities().flying) {
            wasFlying = false;
            return;
        }

        Input input = event.getInput();
        float forward = input.forwardImpulse;
        float strafe = input.leftImpulse;
        boolean up = input.jumping;
        boolean down = input.shiftKeyDown;
        // Vanilla-Flugbewegung ausschalten, wir uebernehmen
        input.forwardImpulse = 0.0F;
        input.leftImpulse = 0.0F;
        input.jumping = false;
        input.shiftKeyDown = false;

        Vec3 velocity = player.getDeltaMovement();
        if (!wasFlying) { // Abheben: kleiner Schub nach oben
            wasFlying = true;
            if (velocity.y < 0.4D) {
                velocity = new Vec3(velocity.x, 0.45D, velocity.z);
            }
        }

        boolean boost = Minecraft.getInstance().options.keySprint.isDown() && forward > 0.0F;
        double max = data.stage().flightSpeed * WyrmbornConfig.FLIGHT_SPEED.get() * (boost ? 1.8D : 1.0D);

        Vec3 look = player.getLookAngle();
        float yaw = player.getYRot() * ((float) Math.PI / 180.0F);
        Vec3 left = new Vec3(Math.cos(yaw), 0.0D, Math.sin(yaw));
        Vec3 desired = look.scale(forward * max * (forward < 0.0F ? 0.5D : 1.0D))
                .add(left.scale(strafe * max * 0.6D))
                .add(0.0D, ((up ? 1.0D : 0.0D) - (down ? 1.0D : 0.0D)) * max * 0.6D, 0.0D);

        double response = desired.lengthSqr() > 1.0E-6D ? 0.10D : 0.07D;
        player.setDeltaMovement(velocity.add(desired.subtract(velocity).scale(response)));
        player.fallDistance = 0.0F;
    }

    /** Einmal pro Client-Tick: Tasten fuer Flug, Formwechsel und Editor. */
    public static void clientTick(Minecraft mc, LocalPlayer player) {
        DragonData data = DragonData.peek(player);

        while (ClientKeys.TOGGLE_FORM.consumeClick()) {
            PacketDistributor.sendToServer(new ActionPayload(ActionPayload.TOGGLE_FORM));
        }
        while (ClientKeys.CUSTOMIZE.consumeClick()) {
            if (data != null && data.unlocked) {
                mc.setScreen(new DragonCustomizeScreen());
            } else {
                player.displayClientMessage(Component.translatable("message.wyrmborn.locked"), true);
            }
        }
        boolean toggleFlight = false;
        while (ClientKeys.TOGGLE_FLIGHT.consumeClick()) {
            toggleFlight = true;
        }

        if (data == null || !data.dragon) {
            pendingFlight = 0;
            return;
        }
        Abilities abilities = player.getAbilities();

        // Abheben vom Boden: erst springen, ein paar Ticks spaeter den Flug einschalten
        if (pendingFlight > 0 && --pendingFlight == 0 && !player.onGround() && abilities.mayfly) {
            abilities.flying = true;
            player.onUpdateAbilities();
        }

        if (toggleFlight) {
            if (!abilities.mayfly) {
                player.displayClientMessage(Component.translatable("message.wyrmborn.too_young"), true);
            } else if (abilities.flying) {
                abilities.flying = false;
                player.onUpdateAbilities();
            } else if (player.onGround()) {
                Vec3 v = player.getDeltaMovement();
                player.setDeltaMovement(v.x, 0.6D, v.z);
                pendingFlight = 3;
                DragonAnimState.getOrCreate(player).beginLocalTakeoff();
            } else {
                abilities.flying = true;
                player.onUpdateAbilities();
            }
        }
    }

    public static void reset() {
        pendingFlight = 0;
        wasFlying = false;
    }

    private DragonFlightController() {}
}
