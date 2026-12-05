package com.wyrmborn;

import java.util.Locale;

import net.minecraft.network.chat.Component;

/** Lebensstufen des Drachen. Alter wird in Ticks gezaehlt, die Schwellen stehen in der Config. */
public enum DragonStage {
    //          Skalierung, Zusatzleben, Zusatzschaden, Flugtempo (Bloecke/Tick), kann fliegen
    HATCHLING(0.45F, -10.0D, 0.0D, 0.0D, false),
    JUVENILE(0.75F, 0.0D, 1.0D, 0.55D, true),
    ADULT(1.0F, 10.0D, 3.0D, 0.80D, true),
    ELDER(1.3F, 20.0D, 5.0D, 1.00D, true);

    public final float scale;
    public final double healthBonus;
    public final double attackBonus;
    public final double flightSpeed;
    public final boolean canFly;

    DragonStage(float scale, double healthBonus, double attackBonus, double flightSpeed, boolean canFly) {
        this.scale = scale;
        this.healthBonus = healthBonus;
        this.attackBonus = attackBonus;
        this.flightSpeed = flightSpeed;
        this.canFly = canFly;
    }

    /** Ab diesem Alter (Ticks) beginnt die Stufe. */
    public int startAge() {
        return switch (this) {
            case HATCHLING -> 0;
            case JUVENILE -> WyrmbornConfig.JUVENILE_AGE.get();
            case ADULT -> Math.max(WyrmbornConfig.ADULT_AGE.get(), WyrmbornConfig.JUVENILE_AGE.get() + 1);
            case ELDER -> Math.max(WyrmbornConfig.ELDER_AGE.get(),
                    Math.max(WyrmbornConfig.ADULT_AGE.get(), WyrmbornConfig.JUVENILE_AGE.get()) + 2);
        };
    }

    public DragonStage next() {
        return this == ELDER ? null : values()[ordinal() + 1];
    }

    public static DragonStage fromAge(int age) {
        DragonStage result = HATCHLING;
        for (DragonStage s : values()) {
            if (age >= s.startAge()) {
                result = s;
            }
        }
        return result;
    }

    public Component displayName() {
        return Component.translatable("stage.wyrmborn." + name().toLowerCase(Locale.ROOT));
    }

    public static DragonStage byName(String name) {
        for (DragonStage s : values()) {
            if (s.name().equalsIgnoreCase(name)) {
                return s;
            }
        }
        return null;
    }
}
