package com.wyrmborn.client;

import com.wyrmborn.DragonData;
import com.wyrmborn.network.SetColorsPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Drachen-Editor (Taste K): Farben von Koerper, Bauch, Fluegelhaut und Augen per Regler oder Vorlage.
 * Die Vorschau zeigt den eigenen Drachen live; beim Schliessen werden die Farben an den Server gesendet.
 */
public class DragonCustomizeScreen extends Screen {
    private static final String[] PART_KEYS = {"body", "belly", "membrane", "eyes"};
    private static final String[] CHANNELS = {"R", "G", "B"};

    // Vorlagen: Anzeigename-Schluessel, Koerper, Bauch, Fluegelhaut, Augen
    private static final String[] PRESET_NAMES = {"ruby", "emerald", "sapphire", "gold", "obsidian", "snow", "amethyst", "ember"};
    private static final int[][] PRESETS = {
            {0xB3261E, 0xE8C27A, 0x7A1510, 0xFFC21A},
            {0x1F8F4E, 0xD9E8A8, 0x0F5A33, 0x7CFF6B},
            {0x2456B8, 0xCFE3FF, 0x14306E, 0x59D4FF},
            {0xD4A21E, 0xFFF0B0, 0x8F6A0E, 0xFF5A1A},
            {0x26262E, 0x6B6B7A, 0x121218, 0xFF3B3B},
            {0xEDEDF2, 0xFFFFFF, 0xB8C7DC, 0x66CCFF},
            {0x7B3FBF, 0xE6D0FF, 0x4B2478, 0xFF66E0},
            {0xE2641A, 0xFFD9A0, 0x8E3306, 0xFFE04D},
    };

    private final int[] colors = new int[4];
    private int selected;

    public DragonCustomizeScreen() {
        super(Component.translatable("screen.wyrmborn.customize"));
        DragonData data = currentData();
        for (int i = 0; i < 4; i++) {
            colors[i] = data.color(i);
        }
    }

    private DragonData currentData() {
        return DragonData.of(Minecraft.getInstance().player);
    }

    @Override
    protected void init() {
        int left = 20;

        addRenderableWidget(Button.builder(partLabel(), b -> {
            selected = (selected + 1) % 4;
            rebuildWidgets();
        }).bounds(left, 28, 136, 20).build());

        for (int c = 0; c < 3; c++) {
            addRenderableWidget(new ColorSlider(left, 54 + c * 22, 160, 20, c));
        }

        for (int i = 0; i < PRESETS.length; i++) {
            final int index = i;
            addRenderableWidget(Button.builder(Component.translatable("preset.wyrmborn." + PRESET_NAMES[i]),
                    b -> applyPreset(index)).bounds(left + (i % 3) * 54, 134 + (i / 3) * 22, 52, 20).build());
        }

        addRenderableWidget(Button.builder(Component.translatable("screen.wyrmborn.reset"), b -> {
            DragonData d = currentData();
            d.resetColors();
            for (int i = 0; i < 4; i++) {
                colors[i] = d.color(i);
            }
            rebuildWidgets();
        }).bounds(left, this.height - 52, 160, 20).build());

        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(left, this.height - 28, 160, 20).build());
    }

    private Component partLabel() {
        return Component.translatable("screen.wyrmborn.part", Component.translatable("screen.wyrmborn.part." + PART_KEYS[selected]));
    }

    private void applyPreset(int index) {
        DragonData d = currentData();
        for (int i = 0; i < 4; i++) {
            colors[i] = PRESETS[index][i];
            d.setColor(i, colors[i]);
        }
        rebuildWidgets();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        g.drawString(this.font, this.title, 20, 12, 0xFFFFFFFF, true);
        g.fill(160, 28, 180, 48, 0xFF000000 | colors[selected]);
        g.drawString(this.font, Component.translatable("screen.wyrmborn.presets"), 20, 122, 0xFFAAAAAA, true);

        int x1 = 200;
        int x2 = this.width - 20;
        if (x2 - x1 > 40 && this.minecraft != null && this.minecraft.player != null) {
            int y1 = 20;
            int y2 = this.height - 20;
            g.fill(x1, y1, x2, y2, 0x66000000);
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, x1, y1, x2, y2, Math.max(20, (y2 - y1) / 4),
                    0.0625F, mouseX, mouseY, this.minecraft.player);
        }
    }

    @Override
    public void onClose() {
        PacketDistributor.sendToServer(new SetColorsPayload(colors[0], colors[1], colors[2], colors[3]));
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** Regler fuer einen Farbkanal (R/G/B) des gerade gewaehlten Bereichs. */
    private class ColorSlider extends AbstractSliderButton {
        private final int channel;

        ColorSlider(int x, int y, int width, int height, int channel) {
            super(x, y, width, height, Component.empty(), ((colors[selected] >> shift(channel)) & 0xFF) / 255.0D);
            this.channel = channel;
            updateMessage();
        }

        private static int shift(int channel) {
            return 16 - 8 * channel;
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal(CHANNELS[channel] + ": " + Math.round(this.value * 255.0D)));
        }

        @Override
        protected void applyValue() {
            int v = (int) Math.round(this.value * 255.0D);
            int s = shift(channel);
            colors[selected] = (colors[selected] & ~(0xFF << s)) | (v << s);
            currentData().setColor(selected, colors[selected]); // Live-Vorschau
        }
    }
}
