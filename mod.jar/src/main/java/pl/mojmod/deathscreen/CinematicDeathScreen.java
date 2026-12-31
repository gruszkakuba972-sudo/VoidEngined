package pl.mojmod.deathscreen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

public class CinematicDeathScreen extends Screen {
    // ===== TUTAJ MOZESZ ZMIENIAC =====
    private static final long CZAS_ANIMACJI = 5000;   // milisekundy
    private static final long CZAS_NAPISU = 1800;     // kiedy wskakuje napis
    // =================================

    private static long start = -1;
    private static boolean bang = false;

    private ButtonWidget button;

    private final boolean preview;

    public CinematicDeathScreen(boolean preview) {
        super(Text.literal(DeathStyle.wybrany().napis()));
        this.preview = preview;
    }

    public boolean isPreview() {
        return preview;
    }

    @Override
    public void removed() {
        if (preview) {
            reset();
        }
    }

    public static void reset() {
        start = -1;
        bang = false;
    }

    @Override
    protected void init() {
        if (start < 0) {
            start = Util.getMeasuringTimeMs();
            if (client.player != null) {
                client.player.playSound(SoundEvents.BLOCK_BEACON_DEACTIVATE, 1.0f, 0.5f);
            }
        }
        button = ButtonWidget.builder(Text.literal(preview ? "Wróć" : "Odródź się"), b -> {
            if (preview) {
                client.setScreen(null);
            } else if (client.player != null) {
                client.player.requestRespawn();
                b.active = false;
            }
        }).dimensions(width / 2 - 75, height * 3 / 4, 150, 20).build();
        button.visible = false;
        addDrawableChild(button);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        long t = Util.getMeasuringTimeMs() - start;

        // 1. swiat powoli szarzeje i ciemnieje
        float fade = clamp(t / (float) CZAS_NAPISU);
        context.fill(0, 0, width, height, argb((int) (150 * fade), DeathStyle.wybrany().tlo()));
        int drobinki = DeathStyle.wybrany().drobinki();
        if (drobinki >= 0) {
            for (int i = 0; i < 80; i++) {
                int x = (i * 89) % Math.max(1, width);
                int y = (int) ((t / (10 + i % 9) + i * 41) % (height + 10));
                // snieg spada, reszta leci do gory
                if (drobinki != 0xFFFFFF) y = height - y;
                context.fill(x, y, x + 2 + i % 3, y + 2 + i % 3, argb((int) (200 * fade), drobinki));
            }
        }

        // 2. czarne pasy jak w filmie
        int bar = (int) (height * 0.12f * fade);
        context.fill(0, 0, width, bar, 0xFF000000);
        context.fill(0, height - bar, width, height, 0xFF000000);

        // 3. blysk na samym poczatku
        if (t < 300) {
            context.fill(0, 0, width, height, argb((int) (180 * (1 - t / 300f)), 0xFFFFFF));
        }

        // 4. ciemny pas i wielki napis
        if (t >= CZAS_NAPISU) {
            if (!bang && client.player != null) {
                client.player.playSound(SoundEvents.BLOCK_ANVIL_LAND, 1.0f, 0.5f);
                bang = true;
            }
            float p = clamp((t - CZAS_NAPISU) / 400f);
            int mid = height / 2;
            context.fill(0, mid - 30, width, mid + 30, argb((int) (170 * p), 0x000000));

            float maxScale = Math.min(5.0f, width * 0.9f / Math.max(1, textRenderer.getWidth(title)));
            float scale = maxScale * (1f + 0.8f * (1 - p) * (1 - p));
            int alpha = Math.max(8, (int) (255 * p));
            context.getMatrices().pushMatrix();
            context.getMatrices().translate(width / 2f, (float) mid);
            context.getMatrices().scale(scale, scale);
            context.drawCenteredTextWithShadow(textRenderer, title, 0, -4, argb(alpha, DeathStyle.wybrany().kolor()));
            context.getMatrices().popMatrix();
        }

        // 5. przycisk dopiero po animacji
        button.visible = t >= CZAS_ANIMACJI;
        super.render(context, mouseX, mouseY, delta);
    }

    // bez domyslnego rozmycia tla
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return preview;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static float clamp(float v) {
        return Math.max(0f, Math.min(1f, v));
    }

    private static int argb(int a, int rgb) {
        return (a << 24) | rgb;
    }
}
