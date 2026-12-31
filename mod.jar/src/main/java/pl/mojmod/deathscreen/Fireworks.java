package pl.mojmod.deathscreen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

/** Noworoczny pokaz na ekranie. */
public final class Fireworks {
    private static final long CZAS = 5000;
    private static long start = -CZAS;

    public static void play() {
        start = Util.getMeasuringTimeMs();
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.playSound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.2f);
        }
    }

    public static void render(DrawContext context) {
        long t = Util.getMeasuringTimeMs() - start;
        if (t < 0 || t > CZAS) return;
        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();
        int[] kolory = {0xFF5555, 0x55FF55, 0x55CCFF, 0xFFD23C, 0xD18CFF};

        for (int f = 0; f < 9; f++) {
            long wiek = t - f * 400L;
            if (wiek < 0 || wiek > 1400) continue;
            float s = wiek / 1400f;
            int cx = width / 8 + (f * 137) % Math.max(1, width * 3 / 4);
            int cy = height / 8 + (f * 71) % Math.max(1, height / 3);
            int alpha = (int) (255 * (1 - s));
            if (alpha < 8) continue;
            float r = 70 * (1 - (1 - s) * (1 - s));
            for (int i = 0; i < 36; i++) {
                double a = i * Math.PI * 2 / 36;
                float d = r * (i % 2 == 0 ? 1f : 0.6f);
                int x = (int) (cx + Math.cos(a) * d);
                int y = (int) (cy + Math.sin(a) * d + 30 * s * s);
                context.fill(x, y, x + 3, y + 3, (alpha << 24) | kolory[f % kolory.length]);
            }
        }
        context.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer,
                Text.literal("SZCZĘŚLIWEGO NOWEGO ROKU!"), width / 2, height / 4,
                0xFF000000 | kolory[(int) (t / 200 % kolory.length)]);
    }
}
