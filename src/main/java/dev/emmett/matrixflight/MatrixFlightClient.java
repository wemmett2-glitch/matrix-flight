package dev.emmett.matrixflight;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

public final class MatrixFlightClient implements ClientModInitializer {
    private static final int GREEN = 0xFF35FF70;
    private static final int DIM_GREEN = 0xAA00B83F;
    private static final int DARK_GREEN = 0x55001808;

    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("matrix_flight", "flight_overlay"),
            MatrixFlightClient::renderOverlay
        );
    }

    private static void renderOverlay(GuiGraphicsExtractor graphics,
                                      net.minecraft.client.DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null || mc.level == null || !mc.player.isFallFlying()) {
            return;
        }

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        long time = Util.getMillis();
        float seconds = time / 1000.0f;

        // A subtle green tint, strongest near the screen edges.
        graphics.fill(0, 0, width, height, DARK_GREEN);

        // Digital rain: stable columns whose glyphs scroll downward.
        int columns = Math.max(12, width / 24);
        for (int col = 0; col < columns; col++) {
            int x = (col * width) / columns;
            int seed = col * 7919 + 37;
            int streamLength = 5 + Math.floorMod(seed, 8);
            float fallSpeed = 38.0f + Math.floorMod(seed * 13, 70);
            int headY = (int) ((time * fallSpeed / 1000.0 + seed * 17L) % (height + 180)) - 90;

            for (int row = 0; row < streamLength; row++) {
                int y = headY - row * 13;
                if (y < -14 || y > height + 14) continue;

                int glyph = Math.floorMod(seed * (row + 3) + (int)(seconds * 5), 16);
                String symbol = GLYPHS[glyph];
                int alpha = Math.max(45, 235 - row * 25);
                int color = (alpha << 24) | (row == 0 ? 0xA0FFB0 : 0x20D85A);
                graphics.text(mc.font, symbol, x, y, color, true);
            }
        }

        // Hyperspace rays radiate outward from the centre.
        int cx = width / 2;
        int cy = height / 2;
        int rayCount = 46;
        float pulse = 0.72f + 0.28f * (float)Math.sin(seconds * 5.0);

        for (int i = 0; i < rayCount; i++) {
            double angle = (Math.PI * 2.0 * i / rayCount) + seconds * 0.12;
            float travel = (float)((time * (0.18 + (i % 5) * 0.035) + i * 83L) % 520L);
            float inner = 35.0f + travel * 0.34f;
            float outer = Math.min(Math.max(width, height), inner + 24.0f + travel * 0.12f);

            int x1 = cx + (int)(Math.cos(angle) * inner);
            int y1 = cy + (int)(Math.sin(angle) * inner);
            int x2 = cx + (int)(Math.cos(angle) * outer);
            int y2 = cy + (int)(Math.sin(angle) * outer);

            drawThinLine(graphics, x1, y1, x2, y2,
                (int)(0x6600FF66 * pulse) | 0x22000000);
        }

        // A faint central portal ring, pulsing as the player moves.
        int radius = 34 + (int)(7.0f * pulse);
        drawRing(graphics, cx, cy, radius, 0x883BFF83);
        drawRing(graphics, cx, cy, radius + 5, 0x443BFF83);

        // Small status label; purely cosmetic.
        graphics.text(mc.font, "MATRIX FLIGHT // HYPERSPACE", 8, 8, GREEN, true);
    }

    private static final String[] GLYPHS = {
        "0", "1", "ア", "カ", "サ", "タ", "ナ", "ハ",
        "マ", "ヤ", "ラ", "ワ", "ネ", "ホ", "ミ", "ヌ"
    };

    private static void drawThinLine(GuiGraphicsExtractor g, int x1, int y1,
                                     int x2, int y2, int color) {
        int steps = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        if (steps <= 0) return;

        for (int i = 0; i <= steps; i += 3) {
            float t = i / (float) steps;
            int x = x1 + Math.round((x2 - x1) * t);
            int y = y1 + Math.round((y2 - y1) * t);
            g.fill(x, y, x + 2, y + 2, color);
        }
    }

    private static void drawRing(GuiGraphicsExtractor g, int cx, int cy,
                                 int radius, int color) {
        int segments = 100;
        for (int i = 0; i < segments; i++) {
            double a = Math.PI * 2.0 * i / segments;
            int x = cx + (int)(Math.cos(a) * radius);
            int y = cy + (int)(Math.sin(a) * radius);
            g.fill(x, y, x + 2, y + 2, color);
        }
    }
}
