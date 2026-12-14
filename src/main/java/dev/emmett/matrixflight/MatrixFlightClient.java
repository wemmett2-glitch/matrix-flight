
package dev.emmett.matrixflight;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

public final class MatrixFlightClient implements ClientModInitializer {

    private static final String[] GLYPHS = {
        "0", "1", "ア", "カ", "サ", "タ", "ナ", "ハ",
        "マ", "ヤ", "ラ", "ワ", "ネ", "ホ", "ミ", "ヌ"
    };

    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("matrix_flight", "flight_overlay"),
            MatrixFlightClient::renderOverlay
        );
    }

    private static void renderOverlay(
        GuiGraphicsExtractor g,
        net.minecraft.client.DeltaTracker deltaTracker
    ) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null || mc.level == null || !mc.player.isFallFlying()) {
            return;
        }

        int w = g.guiWidth();
        int h = g.guiHeight();

        long time = Util.getMillis();
        float s = time / 1000.0f;

        float pulse = 0.8f + 0.2f * (float)Math.sin(s * 4.0);

        // Purple atmosphere
        g.fill(0, 0, w, h, 0x350B001F);
        g.fill(0, 0, w, h, 0x180D003D);

        // Dense Matrix rain
        int columns = Math.max(20, w / 22);

        for (int col = 0; col < columns; col++) {
            int x = col * w / columns;
            int seed = col * 7919 + 37;

            int length = 9 + Math.floorMod(seed, 9);
            float speed = 75 + Math.floorMod(seed * 13, 100);

            int headY = (int)((time * speed / 1000.0 + seed * 17L)
                % (h + 250)) - 125;

            for (int row = 0; row < length; row++) {
                int y = headY - row * 12;

                if (y < -15 || y > h + 15) continue;

                int glyph = Math.floorMod(
                    seed * (row + 3) + (int)(s * 9),
                    GLYPHS.length
                );

                int alpha = Math.max(35, 255 - row * 17);

                int rgb = row == 0 ? 0xB8FFD0 :
                    (row % 3 == 0 ? 0xC050FF : 0x24F078);

                int color = (alpha << 24) | rgb;

                g.text(mc.font, GLYPHS[glyph], x, y, color, true);
            }
        }

        int cx = w / 2;
        int cy = h / 2;
        int maxRadius = Math.max(w, h);

        // Outward hyperspace rays
        for (int i = 0; i < 80; i++) {
            double angle = Math.PI * 2 * i / 80.0 + s * 0.18;

            float travel = (float)(
                (time * (0.35 + (i % 6) * 0.06) + i * 91L) % 650L
            );

            float inner = 18 + travel * 0.25f;
            float outer = Math.min(maxRadius, inner + 45 + travel * 0.45f);

            int x1 = cx + (int)(Math.cos(angle) * inner);
            int y1 = cy + (int)(Math.sin(angle) * inner);
            int x2 = cx + (int)(Math.cos(angle) * outer);
            int y2 = cy + (int)(Math.sin(angle) * outer);

            int color = i % 2 == 0 ? 0xAA9B20FF : 0x886000FF;

            drawLine(g, x1, y1, x2, y2, color);
        }

        // Rotating wormhole rings
        for (int ring = 0; ring < 8; ring++) {
            float wobble = (float)Math.sin(s * 2.5 + ring) * 8;
            int radius = 25 + ring * 25 + (int)wobble;

            int color = ring % 2 == 0
                ? (int)(0xAA * pulse) << 24 | 0xB52CFF
                : (int)(0x99 * pulse) << 24 | 0x6410FF;

            drawRing(g, cx, cy, radius, color, 160);
        }

        // Four swirling spiral arms
        for (int arm = 0; arm < 4; arm++) {
            for (int i = 0; i < 75; i++) {
                float distance = 12 + i * 4.0f;
                double angle =
                    arm * Math.PI / 2.0
                    + i * 0.105
                    - s * 1.8
                    + distance * 0.012;

                int x = cx + (int)(Math.cos(angle) * distance);
                int y = cy + (int)(Math.sin(angle) * distance);

                g.fill(x - 3, y - 3, x + 4, y + 4, 0x553F00FF);
                g.fill(x - 1, y - 1, x + 2, y + 2, 0xCCB040FF);
            }
        }

        // Bright portal core
        int core = 12 + (int)(5 * pulse);

        drawRing(g, cx, cy, core, 0xFFFFB8FF, 100);
        drawRing(g, cx, cy, core + 7, 0xCCB040FF, 100);
        drawRing(g, cx, cy, core + 14, 0x886020FF, 100);

        g.fill(cx - 3, cy - 3, cx + 4, cy + 4, 0xFFFFFFFF);

        // Status label
        g.text(mc.font, "MATRIX FLIGHT // WORMHOLE ACTIVE",
            8, 8, 0xFFD080FF, true);
    }

    private static void drawLine(
        GuiGraphicsExtractor g,
        int x1, int y1, int x2, int y2,
        int color
    ) {
        int steps = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));

        if (steps <= 0) return;

        for (int i = 0; i <= steps; i += 4) {
            float t = i / (float)steps;

            int x = x1 + Math.round((x2 - x1) * t);
            int y = y1 + Math.round((y2 - y1) * t);

            g.fill(x, y, x + 3, y + 3, color);
        }
    }

    private static void drawRing(
        GuiGraphicsExtractor g,
        int cx, int cy, int radius,
        int color, int segments
    ) {
        for (int i = 0; i < segments; i++) {
            double angle = Math.PI * 2 * i / segments;

            int x = cx + (int)(Math.cos(angle) * radius);
            int y = cy + (int)(Math.sin(angle) * radius);

            g.fill(x - 1, y - 1, x + 2, y + 2, color);
        }
    }
}
