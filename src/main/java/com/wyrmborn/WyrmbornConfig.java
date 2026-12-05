package com.wyrmborn;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Alle Stellschrauben: Alterstufen, Fluggeschwindigkeit, Alterungstempo. */
public final class WyrmbornConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.IntValue JUVENILE_AGE;
    public static final ModConfigSpec.IntValue ADULT_AGE;
    public static final ModConfigSpec.IntValue ELDER_AGE;
    public static final ModConfigSpec.DoubleValue AGE_SPEED;
    public static final ModConfigSpec.DoubleValue FLIGHT_SPEED;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.comment("Alter in Ticks (20 Ticks = 1 Sekunde), ab dem die jeweilige Stufe beginnt").push("age");
        JUVENILE_AGE = b.comment("Beginn des Jungdrachen (Standard: 5 Minuten)")
                .defineInRange("juvenileAgeTicks", 6000, 1, Integer.MAX_VALUE / 2);
        ADULT_AGE = b.comment("Beginn des ausgewachsenen Drachen (Standard: 30 Minuten)")
                .defineInRange("adultAgeTicks", 36000, 1, Integer.MAX_VALUE / 2);
        ELDER_AGE = b.comment("Beginn des Urdrachen (Standard: 2 Stunden)")
                .defineInRange("elderAgeTicks", 144000, 1, Integer.MAX_VALUE / 2);
        AGE_SPEED = b.comment("Alterungstempo: 1.0 = Echtzeit, 2.0 = doppelt so schnell")
                .defineInRange("ageSpeed", 1.0D, 0.0D, 1000.0D);
        b.pop();
        b.push("flight");
        FLIGHT_SPEED = b.comment("Multiplikator fuer die Fluggeschwindigkeit (wirkt auf dem Client des Spielers)")
                .defineInRange("flightSpeedMultiplier", 1.0D, 0.1D, 5.0D);
        b.pop();
        SPEC = b.build();
    }

    private WyrmbornConfig() {}
}
