package com.wyrmborn.network;

import com.wyrmborn.DragonData;
import com.wyrmborn.WyrmbornMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

/** Server -> Client: kompletter Drachenzustand eines Spielers. */
public record SyncDragonPayload(int entityId, boolean dragon, boolean unlocked, boolean flying, int age,
                                int body, int belly, int membrane, int eyes) implements CustomPacketPayload {

    public static final Type<SyncDragonPayload> TYPE = new Type<>(WyrmbornMod.id("sync"));
    public static final StreamCodec<FriendlyByteBuf, SyncDragonPayload> STREAM_CODEC =
            StreamCodec.of(SyncDragonPayload::write, SyncDragonPayload::read);

    public static SyncDragonPayload of(Player player, DragonData d) {
        return new SyncDragonPayload(player.getId(), d.dragon, d.unlocked, d.flying, d.age, d.body, d.belly, d.membrane, d.eyes);
    }

    public void applyTo(DragonData d) {
        d.dragon = dragon;
        d.unlocked = unlocked;
        d.flying = flying;
        d.age = age;
        d.body = body;
        d.belly = belly;
        d.membrane = membrane;
        d.eyes = eyes;
    }

    private static void write(FriendlyByteBuf buf, SyncDragonPayload p) {
        buf.writeVarInt(p.entityId);
        buf.writeBoolean(p.dragon);
        buf.writeBoolean(p.unlocked);
        buf.writeBoolean(p.flying);
        buf.writeInt(p.age);
        buf.writeInt(p.body);
        buf.writeInt(p.belly);
        buf.writeInt(p.membrane);
        buf.writeInt(p.eyes);
    }

    private static SyncDragonPayload read(FriendlyByteBuf buf) {
        return new SyncDragonPayload(buf.readVarInt(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean(),
                buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
