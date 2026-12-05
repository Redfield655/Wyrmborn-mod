package com.wyrmborn.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public final class ClientKeys {
    public static final String CATEGORY = "key.categories.wyrmborn";

    public static final KeyMapping TOGGLE_FORM = create("toggle_form", GLFW.GLFW_KEY_G);
    public static final KeyMapping TOGGLE_FLIGHT = create("toggle_flight", GLFW.GLFW_KEY_V);
    public static final KeyMapping CUSTOMIZE = create("customize", GLFW.GLFW_KEY_K);

    private static KeyMapping create(String name, int key) {
        return new KeyMapping("key.wyrmborn." + name, KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM, key, CATEGORY);
    }

    private ClientKeys() {}
}
