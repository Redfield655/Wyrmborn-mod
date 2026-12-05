package com.wyrmborn.client;

import com.wyrmborn.DragonData;
import com.wyrmborn.DragonStage;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

/** Kleine Anzeige oben links: Alterstufe, Alter, Fortschritt zur naechsten Stufe und Flughinweise. */
public final class DragonHud {

    public static void render(GuiGraphics g, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.options.hideGui) {
            return;
        }
        DragonData data = DragonData.peek(player);
        if (data == null || !data.dragon) {
            return;
        }
        Font font = mc.font;
        DragonStage stage = data.stage();
        DragonStage next = stage.next();

        Component title = Component.translatable("hud.wyrmborn.title", stage.displayName());
        Component age = Component.translatable("hud.wyrmborn.age", formatTicks(data.age));
        Component nextLine = next == null
                ? Component.translatable("hud.wyrmborn.max")
                : Component.translatable("hud.wyrmborn.next", next.displayName(), formatTicks(Math.max(0, next.startAge() - data.age)));
        Component flight = stage.canFly
                ? Component.translatable("hud.wyrmborn.flight", key(ClientKeys.TOGGLE_FLIGHT), key(mc.options.keySprint))
                : Component.translatable("hud.wyrmborn.no_flight");

        int width = Math.max(Math.max(font.width(title), font.width(age)), Math.max(font.width(nextLine), font.width(flight))) + 12;
        int x = 6;
        int y = 6;
        int height = 12 + 4 * 11 + 8;

        g.fill(x, y, x + width, y + height, 0x99000000);
        int border = 0xFFB3261E;
        g.fill(x, y, x + width, y + 1, border);
        g.fill(x, y + height - 1, x + width, y + height, border);
        g.fill(x, y, x + 1, y + height, border);
        g.fill(x + width - 1, y, x + width, y + height, border);

        int ty = y + 6;
        g.drawString(font, title, x + 6, ty, 0xFFFFD27F, true);
        g.drawString(font, age, x + 6, ty + 11, 0xFFDDDDDD, true);
        g.drawString(font, nextLine, x + 6, ty + 22, 0xFFDDDDDD, true);

        // Fortschrittsbalken zur naechsten Stufe
        int barX = x + 6;
        int barY = ty + 33;
        int barW = width - 12;
        g.fill(barX, barY, barX + barW, barY + 3, 0xFF303030);
        float progress = 1.0F;
        if (next != null) {
            int span = Math.max(1, next.startAge() - stage.startAge());
            progress = Math.min(1.0F, Math.max(0.0F, (data.age - stage.startAge()) / (float) span));
        }
        g.fill(barX, barY, barX + Math.round(barW * progress), barY + 3, 0xFFFFAA00);

        g.drawString(font, flight, x + 6, barY + 7, stage.canFly ? 0xFF9AD0FF : 0xFFFF8080, true);
    }

    private static Component key(KeyMapping mapping) {
        return mapping.getTranslatedKeyMessage();
    }

    private static String formatTicks(int ticks) {
        int seconds = ticks / 20;
        int h = seconds / 3600;
        int m = (seconds % 3600) / 60;
        int s = seconds % 60;
        return h > 0 ? String.format("%d:%02d:%02d", h, m, s) : String.format("%d:%02d", m, s);
    }

    private DragonHud() {}
}
