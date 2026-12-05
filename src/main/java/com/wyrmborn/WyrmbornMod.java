package com.wyrmborn;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(WyrmbornMod.MODID)
public class WyrmbornMod {
    public static final String MODID = "wyrmborn";

    public WyrmbornMod(IEventBus modBus, ModContainer container) {
        ModItems.ITEMS.register(modBus);
        ModItems.TABS.register(modBus);
        ModAttachments.ATTACHMENTS.register(modBus);
        container.registerConfig(ModConfig.Type.COMMON, WyrmbornConfig.SPEC);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
