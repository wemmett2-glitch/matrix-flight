
package dev.emmett.matrixflight;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

public final class MatrixFlightClient implements ClientModInitializer {

    // Change this to 1, 2, 3, or 4 to switch styles.
    private static final int STYLE = 1;

    private static final int GREEN = 0xFF35FF70;
    private static final int PURPLE = 0xFFB040FF;
    private static final int DARK = 0x44001808;

    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("matrix_flight", "flight_overlay"),
            MatrixFlightClient::renderOverlay
        );
    }

    private static void renderOverlay(
        GuiGraphicsExtractor g,
        net.minecraft.client.DeltaTracker delta
    ) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null || mc.level == null
                || !mc.player.isFallFlying()) {
            return;
        }

        int w = g.guiWidth();
        int h = g.guiHeight();

        long time = Util.getMillis();
        float seconds = time / 1000.0f;

        g.fill(0, 0, w, h, DARK);

        // Matrix-style background symbols.
        int columns = Math.max(12, w / 32);

        for (int col = 0; col < columns; col++) {
            int x = col * w / columns;
            int seed = col * 7919 + 37;
            int headY = (int)((time * 0.045 + seed * 17L)
                    % (h + 120)) - 60;

            for (int row = 0; row < 5; row++) {
                int y = headY - row * 15;

                if (y < 0 || y > h) continue;

                String symbol = GLYPHS[
                    Math.floorMod(seed + row * 7
                    + (int)(seconds * 3), GLYPHS.length)
                ];

                int alpha = Math.max(40, 180 - row * 30);
                g.text(mc.font, symbol, x, y,
                    (alpha << 24) | 0x0035FF70, true);
            }
        }

        int cx = w / 2;
        int horizon = h / 2;

        // Four different visual styles.
        switch (STYLE) {
            case 1 -> drawWireframe(g, cx, horizon, seconds);
            case 2 -> drawGrid(g, w, h, cx, horizon, GREEN);
            case 3 -> drawScanner(g, w, h, cx, horizon, seconds);
            case 4 -> drawWarning(g, w, h, cx, horizon, seconds);
            default -> drawWireframe(g, cx, horizon, seconds);
        }

        g.text(mc.font, "MATRIX FLIGHT // HYPERSPACE",
            8, 8, GREEN, true);
    }

    // STYLE 1: Floating wireframe shapes.
    private static void drawWireframe(
        GuiGraphicsExtractor g, int cx, int cy, float t
    ) {
        int pulse = (int)(Math.sin(t * 2) * 12);

        for (int i = 0; i < 5; i++) {
            int size = 35 + i * 24 + pulse;
            int offset = i * 13;

            drawBox(g,
                cx - size, cy - size,
                cx + size, cy + size,
                offset, i % 2 == 0 ? PURPLE : GREEN);
        }
    }

    // STYLE 2: A perspective 3D grid.
    private static void drawGrid(
        GuiGraphicsExtractor g, int w, int h,
        int cx, int cy, int color
    ) {
        for (int i = -12; i <= 12; i++) {
            int bottomX = cx + i * (w / 12);

            drawLine(g, cx, cy, bottomX, h, color);
        }

        for (int i = 1; i <= 18; i++) {
            float p = i / 18.0f;
            int y = cy + (int)((h - cy) * p * p);

            drawLine(g, 0, y, w, y, color);
        }

        drawLine(g, 0, cy, w, cy, PURPLE);
    }

    // STYLE 3: Grid with a moving scanner.
    private static void drawScanner(
        GuiGraphicsExtractor g, int w, int h,
        int cx, int cy, float t
    ) {
        drawGrid(g, w, h, cx, cy, GREEN);

        int scanY = cy + (int)(
            (0.5 + 0.5 * Math.sin(t * 2)) * (h - cy)
        );

        g.fill(0, scanY - 2, w, scanY + 2, 0x773BFF83);
        drawLine(g, 0, scanY, w, scanY, PURPLE);

        g.text(Minecraft.getInstance().font,
            "SCANNING", 12, scanY - 16, GREEN, true);
    }

    // STYLE 4: Warning-style grid.
    private static void drawWarning(
        GuiGraphicsExtractor g, int w, int h,
        int cx, int cy, float t
    ) {
        drawGrid(g, w, h, cx, cy, PURPLE);

        int pulse = (int)(Math.sin(t * 5) * 20);
        int color = 0xFFFF0000 | (Math.max(0, 100 + pulse) << 24);

        int margin = 30;

        // Screen corner brackets.
        int length = 45;

        drawLine(g, margin, margin, margin + length, margin, color);
        drawLine(g, margin, margin, margin, margin + length, color);

        drawLine(g, w - margin, margin,
            w - margin - length, margin, color);
        drawLine(g, w - margin, margin,
            w - margin, margin + length, color);

        drawLine(g, margin, h - margin,
            margin + length, h - margin, color);
        drawLine(g, margin, h - margin,
            margin, h - margin - length, color);

        drawLine(g, w - margin, h - margin,
            w - margin - length, h - margin, color);
        drawLine(g, w - margin, h - margin,
            w - margin, h - margin - length, color);

        g.text(Minecraft.getInstance().font,
            "WARNING // FLIGHT SCAN",
            12, h - 24, 0xFFFF5555, true);
    }

    // Draws a simple perspective box.
    private static void drawBox(
        GuiGraphicsExtractor g,
        int x1, int y1, int x2, int y2,
        int offset, int color
    ) {
        drawLine(g, x1, y1, x2, y1, color);
        drawLine(g, x2, y1, x2, y2, color);
        drawLine(g, x2, y2, x1, y2, color);
        drawLine(g, x1, y2, x1, y1, color);

        drawLine(g, x1 + offset, y1 - offset,
            x2 + offset, y1 - offset, color);
        drawLine(g, x2 + offset, y1 - offset,
            x2 + offset, y2 - offset, color);
        drawLine(g, x2 + offset, y2 - offset,
            x1 + offset, y2 - offset, color);
        drawLine(g, x1 + offset, y2 - offset,
            x1 + offset, y1 - offset, color);

        drawLine(g, x1, y1, x1 + offset, y1 - offset, color);
        drawLine(g, x2, y1, x2 + offset, y1 - offset, color);
        drawLine(g, x2, y2, x2 + offset, y2 - offset, color);
        drawLine(g, x1, y2, x1 + offset, y2 - offset, color);
    }

    private static void drawLine(
        GuiGraphicsExtractor g,
        int x1, int y1, int x2, int y2, int color
    ) {
        int steps = Math.max(
            Math.abs(x2 - x1), Math.abs(y2 - y1)
        );

        if (steps == 0) return;

        for (int i = 0; i <= steps; i += 3) {
            float p = i / (float)steps;

            int x = x1 + Math.round((x2 - x1) * p);
            int y = y1 + Math.round((y2 - y1) * p);

            g.fill(x, y, x + 2, y + 2, color);
        }
    }

    private static final String[] GLYPHS = {
        "0", "1", "ア", "カ", "サ", "タ", "ナ", "ハ",
        "マ", "ヤ", "ラ", "fish", "ネ", "ホ", "ミ", "ヌ"
    };
}
