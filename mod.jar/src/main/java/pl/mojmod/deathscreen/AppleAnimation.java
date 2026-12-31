package pl.mojmod.deathscreen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

/** Jedna animacja znalezienia jablka. enchanted = wersja legendarna. */
public class AppleAnimation {
    private final boolean enchanted;
    private final long start = Util.getMeasuringTimeMs();
    private final long duration;

    public AppleAnimation(boolean enchanted) {
        this.enchanted = enchanted;
        this.duration = enchanted ? 4000 : 2500;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.playSound(enchanted
                    ? SoundEvents.UI_TOAST_CHALLENGE_COMPLETE
                    : SoundEvents.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
        }
    }

    public void render(DrawContext context, int width, int height) {
        long t = Util.getMeasuringTimeMs() - start;
        if (t > duration) return;

        float fadeOut = Math.min(1f, (duration - t) / 500f);
        float in = Math.min(1f, t / 500f);
        // "sprezynka": wyskakuje troche za duze i wraca
        float u = in - 1f;
        float pop = 1f + 2.7f * u * u * u + 1.7f * u * u;
        float cx = width / 2f;
        float cy = height / 2f;

        context.fill(0, 0, width, height, argb((int) ((enchanted ? 170 : 110) * fadeOut), 0x000000));

        var m = context.getMatrices();

        // obracajace sie promienie
        int rays = enchanted ? 16 : 8;
        for (int i = 0; i < rays; i++) {
            m.pushMatrix();
            m.translate(cx, cy);
            m.rotate(t / 900f + i * (float) (Math.PI * 2) / rays);
            int color = enchanted && i % 2 == 0 ? 0xB455FF : 0xFFD23C;
            int length = (int) ((enchanted ? 150 : 90) * pop);
            context.fill(20, -3, length, 3, argb((int) (110 * fadeOut), color));
            context.fill(length, -1, length + 30, 1, argb((int) (60 * fadeOut), color));
            m.popMatrix();
        }

        // wybuch iskier
        int sparks = enchanted ? 90 : 35;
        for (int i = 0; i < sparks; i++) {
            double angle = i * 2.39996;
            float speed = 40 + (i * 37) % 110;
            float s = t / 1000f;
            int x = (int) (cx + Math.cos(angle) * speed * s);
            int y = (int) (cy + Math.sin(angle) * speed * s + 30 * s * s);
            int color = !enchanted ? (i % 2 == 0 ? 0xFFD23C : 0xFFF5B0)
                    : (i % 3 == 0 ? 0xFF55FF : i % 3 == 1 ? 0x55FFFF : 0xFFD23C);
            context.fill(x, y, x + 3, y + 3, argb((int) (255 * fadeOut), color));
        }

        // wielkie, bujajace sie jablko
        float size = (enchanted ? 6f : 4f) * pop * fadeOut;
        m.pushMatrix();
        m.translate(cx, cy + (float) Math.sin(t / 200.0) * 5);
        m.rotate((float) Math.sin(t / 300.0) * 0.25f);
        m.scale(size, size);
        context.drawItem(new ItemStack(enchanted ? Items.ENCHANTED_GOLDEN_APPLE : Items.GOLDEN_APPLE), -8, -8);
        m.popMatrix();

        // napis
        Text text = Text.literal(enchanted ? "ZACZAROWANE ZŁOTE JABŁKO!" : "ZŁOTE JABŁKO!");
        int color = !enchanted ? 0xFFD23C : ((t / 150) % 2 == 0 ? 0xFF55FF : 0xFFD23C);
        m.pushMatrix();
        m.translate(cx, cy + (enchanted ? 70 : 52));
        m.scale(1.5f * pop, 1.5f * pop);
        context.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, text, 0, 0,
                argb(Math.max(8, (int) (255 * fadeOut)), color));
        m.popMatrix();
    }

    private static int argb(int a, int rgb) {
        return (a << 24) | rgb;
    }
}
