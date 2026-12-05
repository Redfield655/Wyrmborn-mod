package com.wyrmborn.client;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.wyrmborn.DragonData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

/**
 * Animationszustand eines Drachen (nur Client, fuer lokale und fremde Spieler).
 * Enthaelt die weich nachgefuehrten Werte fuer Flug, Fluegelschlag, Kurvenneigung und die Start-Animation.
 */
public final class DragonAnimState {
    public static final int TAKEOFF_TICKS = 28;

    private static final Map<UUID, DragonAnimState> STATES = new HashMap<>();

    public float flight, flightO;      // 0 = am Boden, 1 = Flugpose (Koerper waagerecht)
    public float bank, bankO;          // Kurvenneigung (rad)
    public float speed01, speed01O;    // Tempo 0..1
    public float phase, phaseO;        // Fluegelschlag-Phase (rad)
    public int takeoffTicks = -1;      // -1 = keine Start-Animation aktiv
    private boolean wasFlying;

    // ---------------------------------------------------------------- Verwaltung

    public static DragonAnimState getOrCreate(Player player) {
        return STATES.computeIfAbsent(player.getUUID(), id -> new DragonAnimState());
    }

    public static void tickAll(Minecraft mc) {
        ClientLevel level = mc.level;
        if (level == null) {
            return;
        }
        for (AbstractClientPlayer player : level.players()) {
            DragonData data = DragonData.peek(player);
            if (data == null || !data.dragon) {
                STATES.remove(player.getUUID());
                continue;
            }
            boolean fly = player == mc.player ? player.getAbilities().flying : data.flying;
            getOrCreate(player).tick(player, fly);
        }
        if (mc.player != null && mc.player.tickCount % 100 == 0) {
            STATES.keySet().removeIf(id -> level.getPlayerByUUID(id) == null);
        }
    }

    public static void clear() {
        STATES.clear();
    }

    // ---------------------------------------------------------------- Tick

    /** Lokaler Spieler drueckt die Flugtaste am Boden: Anlauf-Animation sofort starten. */
    public void beginLocalTakeoff() {
        takeoffTicks = 0;
    }

    public void tick(Player p, boolean fly) {
        flightO = flight;
        bankO = bank;
        speed01O = speed01;
        phaseO = phase;

        double dx = p.getX() - p.xo;
        double dy = p.getY() - p.yo;
        double dz = p.getZ() - p.zo;
        float sp = Mth.clamp((float) Math.sqrt(dx * dx + dy * dy + dz * dz) / 1.2F, 0F, 1F);
        speed01 += (sp - speed01) * 0.2F;

        // Start-Animation: beim Abheben (ohne Anlauf direkt in der Absprungphase beginnen)
        if (fly && !wasFlying && takeoffTicks < 0) {
            takeoffTicks = (int) (0.22F * TAKEOFF_TICKS);
        }
        wasFlying = fly;
        if (takeoffTicks >= 0) {
            takeoffTicks++;
            float u = takeoffTicks / (float) TAKEOFF_TICKS;
            if (takeoffTicks >= TAKEOFF_TICKS || (!fly && u > 0.25F)) {
                takeoffTicks = -1;
            }
        }

        if (takeoffTicks >= 0) {
            float u = takeoffTicks / (float) TAKEOFF_TICKS;
            flight = ease((u - 0.2F) / 0.5F);
        } else {
            flight += ((fly ? 1F : 0F) - flight) * 0.15F;
        }

        if (fly || flight > 0.2F) {
            float rate = Mth.lerp(speed01, 0.42F, 0.30F) + (dy > 0.05D ? 0.08F : 0F);
            phase += rate;
        }

        float yawDelta = Mth.wrapDegrees(p.getYRot() - p.yRotO);
        float targetBank = fly ? Mth.clamp(yawDelta * 0.025F, -0.6F, 0.6F) : 0F;
        bank += (targetBank - bank) * 0.25F;
    }

    // ---------------------------------------------------------------- interpolierte Werte

    public float flight(float pt) { return Mth.lerp(pt, flightO, flight); }
    public float bank(float pt) { return Mth.lerp(pt, bankO, bank); }
    public float speed01(float pt) { return Mth.lerp(pt, speed01O, speed01); }
    public float wingPhase(float pt) { return Mth.lerp(pt, phaseO, phase); }

    /** Fortschritt der Start-Animation 0..1, -1 wenn keine laeuft. */
    public float takeoffU(float pt) {
        return takeoffTicks < 0 ? -1F : Mth.clamp((takeoffTicks + pt) / TAKEOFF_TICKS, 0F, 1F);
    }

    // ---------------------------------------------------------------- Kurven der Start-Animation
    // Ablauf: Kauern (0-0.25) -> Absprung/Kraftschlag (0.25-0.5) -> Aufwaertsschlaege (0.5-0.75) -> Reiseflug

    public static float ease(float x) {
        x = Mth.clamp(x, 0F, 1F);
        return x * x * (3F - 2F * x);
    }

    public static float crouch(float u) {
        if (u < 0.25F) return ease(u / 0.25F);
        if (u < 0.45F) return 1F - ease((u - 0.25F) / 0.20F);
        return 0F;
    }

    public static float roar(float u) {
        return Mth.sin(Mth.clamp(u / 0.55F, 0F, 1F) * Mth.PI);
    }

    public static float wingLift(float u) {
        if (u < 0.25F) return Mth.lerp(ease(u / 0.25F), 0.9F, 1.45F);
        if (u < 0.5F) return Mth.lerp(ease((u - 0.25F) / 0.25F), 1.45F, -0.45F);
        if (u < 0.75F) return Mth.lerp(ease((u - 0.5F) / 0.25F), -0.45F, 0.7F);
        return Mth.lerp(ease((u - 0.75F) / 0.25F), 0.7F, 0.45F);
    }

    public static float wingOpen(float u) {
        return u < 0.25F ? Mth.lerp(ease(u / 0.25F), 0.18F, 0.7F) : 1F;
    }

    /** Wie stark die Start-Kurve die normale Animation uebersteuert (blendet am Ende aus). */
    public static float takeoffWeight(float u) {
        return u < 0.7F ? 1F : 1F - ease((u - 0.7F) / 0.3F);
    }
}
