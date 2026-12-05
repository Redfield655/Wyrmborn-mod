package com.wyrmborn.network;

import com.wyrmborn.WyrmbornMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client -> Server: eine einfache Aktion (aktuell: Form wechseln). */
public record ActionPayload(int action) implements CustomPacketPayload {
    public static final int TOGGLE_FORM = 0;

    public static final Type<ActionPayload> TYPE = new Type<>(WyrmbornMod.id("action"));
    public static final StreamCodec<FriendlyByteBuf, ActionPayload> STREAM_CODEC =
            StreamCodec.of((buf, p) -> buf.writeVarInt(p.action), buf -> new ActionPayload(buf.readVarInt()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
