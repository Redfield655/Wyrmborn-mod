package com.wyrmborn.network;

import com.wyrmborn.WyrmbornMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client -> Server: neue Drachenfarben (0xRRGGBB). */
public record SetColorsPayload(int body, int belly, int membrane, int eyes) implements CustomPacketPayload {
    public static final Type<SetColorsPayload> TYPE = new Type<>(WyrmbornMod.id("colors"));
    public static final StreamCodec<FriendlyByteBuf, SetColorsPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeInt(p.body);
                buf.writeInt(p.belly);
                buf.writeInt(p.membrane);
                buf.writeInt(p.eyes);
            },
            buf -> new SetColorsPayload(buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
