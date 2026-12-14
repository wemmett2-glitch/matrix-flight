
package dev.emmett.matrixflight;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

public final class MatrixFlightClient implements ClientModInitializer {

    private static final int PURPLE = 0xFFB43CFF;
    private static final int GREEN = 0xFF35FF70;
    private static final int DARK = 0x33000810;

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
        int cx = w / 2;
        int horizon = (int)(h * 0.54);
        float time = Util.getMillis() / 1000.0f;

        g.fill(0, 0, w, h, DARK);

        drawMatrixRain(g, mc, w, h, time);
        drawPerspectiveGrid(g, w, h, cx, horizon);
        drawWireframeCubes(g, w, h, time);

        g.text(mc.font, "MATRIX FLIGHT // HYPERSPACE",
            12, 10, GREEN, true);
    }

    // Purple-to-green Matrix rain.
    private static void drawMatrixRain(
        GuiGraphicsExtractor g, Minecraft mc,
        int w, int h, float time
    ) {
        int columns = Math.max(12, w / 35);

        for (int col = 0; col < columns; col++) {
            int x = col * w / columns;
            int seed = col * 7919 + 37;
            int headY = (int)((time * 65 + seed * 17L) % (h + 120)) - 60;

            int color = gradient(x, w);

            for (int row = 0; row < 6; row++) {
                int y = headY - row * 16;
                if (y < 0 || y > h) continue;

                String symbol = GLYPHS[Math.floorMod(
                    seed + row * 7 + (int)(time * 3),
                    GLYPHS.length
                )];

                g.text(mc.font, symbol, x, y,
                    row == 0 ? color : fade(color, 0.75f - row * 0.1f),
                    true);
            }
        }
    }

    // Perspective grid extending toward the horizon.
    private static void drawPerspectiveGrid(
        GuiGraphicsExtractor g, int w, int h,
        int cx, int horizon
    ) {
        for (int i = -12; i <= 12; i++) {
            int bottomX = cx + i * (w / 12);
            gradientLine(g, cx, horizon, bottomX, h, w);
        }

        for (int i = 1; i <= 20; i++) {
            float p = i / 20.0f;
            int y = horizon + (int)((h - horizon) * p * p);
            gradientLine(g, 0, y, w, y, w);
        }

        gradientLine(g, 0, horizon, w, horizon, w);
    }

    // Floating wireframe cubes around the grid.
    private static void drawWireframeCubes(
        GuiGraphicsExtractor g, int w, int h, float time
    ) {
        int[][] cubes = {
            {w / 40, h / 2, 95, 105, 24},
            {w / 7, h / 2 + 35, 65, 65, 18},
            {w / 3, h / 2 - 35, 52, 65, 15},
            {w * 3 / 4, h / 2 - 50, 75, 80, 20},
            {w * 9 / 10, h / 2 - 5, 100, 115, 25},
            {w * 3 / 5, h / 2 + 20, 38, 45, 12}
        };

        for (int i = 0; i < cubes.length; i++) {
            int[] c = cubes[i];

            int pulse = (int)(Math.sin(time * 1.5f + i) * 5);
            int size = c[2] + pulse;
            int height = c[3] + pulse;
            int depth = c[4];

            drawCube(g,
                c[0], c[1],
                size, height, depth, w);
        }
    }

    private static void drawCube(
        GuiGraphicsExtractor g,
        int x, int y, int width, int height,
        int depth, int screenWidth
    ) {
        int x2 = x + width;
        int y2 = y + height;
        int bx = x + depth;
        int by = y - depth;

        gradientLine(g, x, y, x2, y, screenWidth);
        gradientLine(g, x2, y, x2, y2, screenWidth);
        gradientLine(g, x2, y2, x, y2, screenWidth);
        gradientLine(g, x, y2, x, y, screenWidth);

        gradientLine(g, bx, by, bx + width, by, screenWidth);
        gradientLine(g, bx + width, by,
            bx + width, by + height, screenWidth);
        gradientLine(g, bx + width, by + height,
            bx, by + height, screenWidth);
        gradientLine(g, bx, by + height, bx, by, screenWidth);

        gradientLine(g, x, y, bx, by, screenWidth);
        gradientLine(g, x2, y, bx + width, by, screenWidth);
        gradientLine(g, x2, y2,
            bx + width, by + height, screenWidth);
        gradientLine(g, x, y2, bx, by + height, screenWidth);
    }

    // Draws a line whose color changes along its length.
    private static void gradientLine(
        GuiGraphicsExtractor g,
        int x1, int y1, int x2, int y2,
        int screenWidth
    ) {
        int steps = Math.max(
            Math.abs(x2 - x1), Math.abs(y2 - y1)
        );

        if (steps == 0) {
            g.fill(x1, y1, x1 + 2, y1 + 2,
                gradient(x1, screenWidth));
            return;
        }

        for (int i = 0; i <= steps; i += 2) {
            float p = i / (float)steps;
            int x = x1 + Math.round((x2 - x1) * p);
            int y = y1 + Math.round((y2 - y1) * p);

            g.fill(x, y, x + 2, y + 2,
                gradient(x, screenWidth));
        }
    }

    // Blends purple on the left into green on the right.
    private static int gradient(int x, int width) {
        float p = Math.max(0, Math.min(1, x / (float)width));

        int r = (int)(0xB4 * (1 - p) + 0x35 * p);
        int green = (int)(0x3C * (1 - p) + 0xFF * p);
        int b = (int)(0xFF * (1 - p) + 0x70 * p);

        return 0xFF000000 | (r << 16) | (green << 8) | b;
    }

    private static int fade(int color, float amount) {
        int a = (int)(255 * Math.max(0, Math.min(1, amount)));
        return (color & 0x00FFFFFF) | (a << 24);
    }

    private static final String[] GLYPHS = {
        "0", "1", "fish", "カ", "サ", "タ", "ナ", "ハ",
        "マ", "ヤ", "ラ", "ワ", "ネ", "ホ", "ミ", "ヌ"
    };
}

