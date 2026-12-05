package com.wyrmborn.client;

import java.io.InputStream;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import com.mojang.blaze3d.platform.NativeImage;
import com.wyrmborn.DragonData;
import com.wyrmborn.WyrmbornMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;

/**
 * Faerbt die helle Schuppen-Vorlage zur Laufzeit ein. Jede Farbkombination bekommt eine eigene Textur
 * (mit LRU-Cache). So reicht ein einziger Render-Durchgang, und die Farben sind frei waehlbar.
 *
 * Bereiche der Vorlage (128x128): Koerper (0,0)-(64,64), Bauch (64,0)-(128,32), Fluegelhaut (64,32)-(128,64),
 * Knochen/Hoerner/Krallen (0,64)-(64,96, ungefaerbt), Augen (64,64)-(96,80).
 */
public final class DragonTextures {
    public static final ResourceLocation BASE = WyrmbornMod.id("textures/entity/dragon_base.png");
    private static final int MAX_ENTRIES = 48;

    private static NativeImage base;
    private static final Map<String, ResourceLocation> CACHE = new LinkedHashMap<>(16, 0.75F, true);

    public static ResourceLocation get(DragonData d) {
        String key = String.format("%06x%06x%06x%06x", d.body & 0xFFFFFF, d.belly & 0xFFFFFF,
                d.membrane & 0xFFFFFF, d.eyes & 0xFFFFFF);
        ResourceLocation cached = CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        try {
            NativeImage src = loadBase();
            NativeImage out = new NativeImage(src.getWidth(), src.getHeight(), false);
            for (int y = 0; y < src.getHeight(); y++) {
                for (int x = 0; x < src.getWidth(); x++) {
                    int abgr = src.getPixelRGBA(x, y);
                    int a = abgr >>> 24;
                    if (a == 0) {
                        out.setPixelRGBA(x, y, 0);
                        continue;
                    }
                    int r = abgr & 0xFF;
                    int g = (abgr >> 8) & 0xFF;
                    int b = (abgr >> 16) & 0xFF;
                    int tint = tintFor(x, y, d);
                    if (tint >= 0) {
                        r = mul(r, (tint >> 16) & 0xFF);
                        g = mul(g, (tint >> 8) & 0xFF);
                        b = mul(b, tint & 0xFF);
                    }
                    out.setPixelRGBA(x, y, (a << 24) | (b << 16) | (g << 8) | r);
                }
            }
            ResourceLocation id = WyrmbornMod.id("dynamic/dragon_" + key);
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(out));
            CACHE.put(key, id);
            evict();
            return id;
        } catch (Exception e) {
            return BASE; // Notloesung: ungefaerbte Vorlage
        }
    }

    private static int tintFor(int x, int y, DragonData d) {
        if (x < 64 && y < 64) return d.body;
        if (x >= 64 && y < 32) return d.belly;
        if (x >= 64 && y >= 32 && y < 64) return d.membrane;
        if (x >= 64 && x < 96 && y >= 64 && y < 80) return d.eyes;
        return -1; // Knochen und Rest bleiben unveraendert
    }

    private static int mul(int c, int tint) {
        return Math.min(255, Math.round(c * tint / 255.0F * 1.12F));
    }

    private static NativeImage loadBase() throws Exception {
        if (base == null) {
            try (InputStream in = Minecraft.getInstance().getResourceManager().open(BASE)) {
                base = NativeImage.read(in);
            }
        }
        return base;
    }

    private static void evict() {
        TextureManager tm = Minecraft.getInstance().getTextureManager();
        while (CACHE.size() > MAX_ENTRIES) {
            Iterator<Map.Entry<String, ResourceLocation>> it = CACHE.entrySet().iterator();
            Map.Entry<String, ResourceLocation> eldest = it.next();
            tm.release(eldest.getValue());
            it.remove();
        }
    }

    public static void clear() {
        TextureManager tm = Minecraft.getInstance().getTextureManager();
        for (ResourceLocation id : CACHE.values()) {
            tm.release(id);
        }
        CACHE.clear();
        if (base != null) {
            base.close();
            base = null;
        }
    }

    private DragonTextures() {}
}
