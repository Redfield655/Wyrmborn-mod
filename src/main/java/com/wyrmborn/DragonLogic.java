package com.wyrmborn;

import com.wyrmborn.network.SyncDragonPayload;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Abilities;
import net.neoforged.neoforge.network.PacketDistributor;

/** Serverseitige Drachenlogik: Formwechsel, Attribute je Alterstufe, Flugerlaubnis, Synchronisation. */
public final class DragonLogic {
    private static final ResourceLocation SCALE_ID = WyrmbornMod.id("dragon_scale");
    private static final ResourceLocation HEALTH_ID = WyrmbornMod.id("dragon_health");
    private static final ResourceLocation ATTACK_ID = WyrmbornMod.id("dragon_attack");
    private static final ResourceLocation FALL_ID = WyrmbornMod.id("dragon_fall");

    public static void setDragon(ServerPlayer player, boolean dragon) {
        DragonData data = DragonData.of(player);
        data.dragon = dragon;
        if (dragon) {
            data.unlocked = true;
        } else {
            data.flying = false;
        }
        refresh(player, data);
        syncToAll(player);
    }

    public static void setAge(ServerPlayer player, int age) {
        DragonData data = DragonData.of(player);
        data.age = Math.max(0, age);
        data.ageRemainder = 0.0D;
        refresh(player, data);
        syncToAll(player);
    }

    public static void refresh(ServerPlayer player, DragonData data) {
        applyAttributes(player, data);
        applyFlight(player, data);
    }

    /** Groesse, Leben, Schaden und Fallschutz je nach Alterstufe (nur in Drachenform). */
    public static void applyAttributes(ServerPlayer player, DragonData data) {
        DragonStage stage = data.stage();
        boolean on = data.dragon;
        setModifier(player, Attributes.SCALE, SCALE_ID, stage.scale - 1.0D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, on);
        setModifier(player, Attributes.MAX_HEALTH, HEALTH_ID, stage.healthBonus, AttributeModifier.Operation.ADD_VALUE, on);
        setModifier(player, Attributes.ATTACK_DAMAGE, ATTACK_ID, stage.attackBonus, AttributeModifier.Operation.ADD_VALUE, on);
        setModifier(player, Attributes.SAFE_FALL_DISTANCE, FALL_ID, 8.0D, AttributeModifier.Operation.ADD_VALUE, on);
        data.appliedStage = stage;
        data.appliedDragon = on;
    }

    private static void setModifier(ServerPlayer player, Holder<Attribute> attribute, ResourceLocation id,
                                    double amount, AttributeModifier.Operation operation, boolean enabled) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        if (enabled) {
            instance.addOrUpdateTransientModifier(new AttributeModifier(id, amount, operation));
        } else {
            instance.removeModifier(id);
        }
    }

    /**
     * Gibt der Spielerfigur die Flugerlaubnis (Abilities.mayfly). Dadurch gibt es keinen Fly-Kick und
     * keinen Fallschaden. Das ist ein echtes Flugsystem und hat nichts mit der Elytra zu tun.
     */
    public static void applyFlight(ServerPlayer player, DragonData data) {
        boolean wantFly = data.dragon && data.stage().canFly;
        Abilities abilities = player.getAbilities();
        if (wantFly) {
            if (!abilities.mayfly) {
                abilities.mayfly = true;
                player.onUpdateAbilities();
            }
            data.flightGranted = true;
        } else if (data.flightGranted) {
            data.flightGranted = false;
            if (!player.isCreative() && !player.isSpectator()) {
                abilities.mayfly = false;
                abilities.flying = false;
            }
            player.onUpdateAbilities();
        }
    }

    public static void syncToAll(ServerPlayer player) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, SyncDragonPayload.of(player, DragonData.of(player)));
    }

    public static void syncSelf(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, SyncDragonPayload.of(player, DragonData.of(player)));
    }

    public static void syncTo(ServerPlayer receiver, ServerPlayer target) {
        PacketDistributor.sendToPlayer(receiver, SyncDragonPayload.of(target, DragonData.of(target)));
    }

    private DragonLogic() {}
}
