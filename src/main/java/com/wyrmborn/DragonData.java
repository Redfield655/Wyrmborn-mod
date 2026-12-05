package com.wyrmborn;

import javax.annotation.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.player.Player;

/**
 * Drachen-Zustand eines Spielers (als NeoForge-Attachment gespeichert, ueberlebt den Tod).
 * Farben sind 0xRRGGBB.
 */
public class DragonData {
    public static final int DEFAULT_BODY = 0xB3261E;
    public static final int DEFAULT_BELLY = 0xE8C27A;
    public static final int DEFAULT_MEMBRANE = 0x7A1510;
    public static final int DEFAULT_EYES = 0xFFC21A;

    public static final Codec<DragonData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.BOOL.optionalFieldOf("dragon", false).forGetter(d -> d.dragon),
            Codec.BOOL.optionalFieldOf("unlocked", false).forGetter(d -> d.unlocked),
            Codec.INT.optionalFieldOf("age", 0).forGetter(d -> d.age),
            Codec.INT.optionalFieldOf("body", DEFAULT_BODY).forGetter(d -> d.body),
            Codec.INT.optionalFieldOf("belly", DEFAULT_BELLY).forGetter(d -> d.belly),
            Codec.INT.optionalFieldOf("membrane", DEFAULT_MEMBRANE).forGetter(d -> d.membrane),
            Codec.INT.optionalFieldOf("eyes", DEFAULT_EYES).forGetter(d -> d.eyes)
    ).apply(i, DragonData::new));

    // gespeichert
    public boolean dragon;      // aktuell in Drachenform
    public boolean unlocked;    // Drachenherz benutzt -> darf die Form frei wechseln
    public int age;             // Alter in Ticks (zaehlt nur in Drachenform)
    public int body = DEFAULT_BODY;
    public int belly = DEFAULT_BELLY;
    public int membrane = DEFAULT_MEMBRANE;
    public int eyes = DEFAULT_EYES;

    // nicht gespeichert (wird synchronisiert bzw. nur lokal gebraucht)
    public boolean flying;
    public double ageRemainder;
    public boolean flightGranted;
    public boolean appliedDragon;
    @Nullable
    public DragonStage appliedStage;

    public DragonData() {}

    public DragonData(boolean dragon, boolean unlocked, int age, int body, int belly, int membrane, int eyes) {
        this.dragon = dragon;
        this.unlocked = unlocked;
        this.age = age;
        this.body = body;
        this.belly = belly;
        this.membrane = membrane;
        this.eyes = eyes;
    }

    /** Liefert die Daten nur, wenn der Spieler schon welche hat (haengt keine Standardwerte an). */
    @Nullable
    public static DragonData peek(Player player) {
        return player.hasData(ModAttachments.DRAGON) ? player.getData(ModAttachments.DRAGON) : null;
    }

    public static DragonData of(Player player) {
        return player.getData(ModAttachments.DRAGON);
    }

    public DragonStage stage() {
        return DragonStage.fromAge(age);
    }

    public int color(int index) {
        return switch (index) {
            case 0 -> body;
            case 1 -> belly;
            case 2 -> membrane;
            default -> eyes;
        };
    }

    public void setColor(int index, int rgb) {
        rgb &= 0xFFFFFF;
        switch (index) {
            case 0 -> body = rgb;
            case 1 -> belly = rgb;
            case 2 -> membrane = rgb;
            default -> eyes = rgb;
        }
    }

    public void resetColors() {
        body = DEFAULT_BODY;
        belly = DEFAULT_BELLY;
        membrane = DEFAULT_MEMBRANE;
        eyes = DEFAULT_EYES;
    }
}
