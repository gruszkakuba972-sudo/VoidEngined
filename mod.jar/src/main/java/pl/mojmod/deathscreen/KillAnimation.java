package pl.mojmod.deathscreen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

/** Fioletowo-czarna "otchlan" po zabiciu gracza albo moba. */
public final class KillAnimation {
    private static final long CZAS = 1800;
    private static final long SERIA = 10000;

    private static long start = -CZAS;
    private static int seria;
    private static String ofiara = "";

    public static void play(String nazwa) {
        long now = Util.getMeasuringTimeMs();
        seria = now - start < SERIA ? seria + 1 : 1;
        start = now;
        ofiara = nazwa;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.playSound(SoundEvents.ENTITY_ENDERMAN_TELEPORT, 1.0f, 0.5f);
        }
    }

    /** Czasteczki w miejscu, gdzie padla ofiara. */
    public static void burst(MinecraftClient client, LivingEntity mob) {
        if (client.world == null) return;
        for (int i = 0; i < 80; i++) {
            double a = i * 0.5;
            double h = i / 80.0 * 2.5;
            double r = 0.9 - h * 0.25;
            double x = mob.getX() + Math.cos(a) * r;
            double z = mob.getZ() + Math.sin(a) * r;
            client.world.addParticleClient(ParticleTypes.REVERSE_PORTAL, x, mob.getY() + h, z, 0, 0.08, 0);
            client.world.addParticleClient(ParticleTypes.WITCH, x, mob.getY() + h, z, 0, 0, 0);
            if (i % 4 == 0) {
                client.world.addParticleClient(ParticleTypes.SQUID_INK, x, mob.getY() + 1, z,
                        Math.cos(a) * 0.15, 0.05, Math.sin(a) * 0.15);
            }
        }
    }

    public static void render(DrawContext context) {
        long t = Util.getMeasuringTimeMs() - start;
        if (t < 0 || t > CZAS) return;

        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();
        float fade = Math.min(1f, (CZAS - t) / 500f);
        float in = Math.min(1f, t / 250f);
        float cx = width / 2f;

        // fioletowe brzegi ekranu
        for (int i = 0; i < 12; i++) {
            int color = argb((int) ((150 - i * 12) * fade), i < 4 ? 0x12001F : 0x7A1FD1);
            int d = i * 4;
            context.fill(d, d, width - d, d + 4, color);
            context.fill(d, height - d - 4, width - d, height - d, color);
            context.fill(d, d + 4, d + 4, height - d - 4, color);
            context.fill(width - d - 4, d + 4, width - d, height - d - 4, color);
        }

        var m = context.getMatrices();

        // wir nad celownikiem, zasysa sie do srodka
        float vy = height * 0.28f;
        for (int i = 0; i < 40; i++) {
            float r = (10 + (i * 7) % 50) * (1.6f - in * 0.6f) * fade;
            m.pushMatrix();
            m.translate(cx, vy);
            m.rotate(i * 0.9f + t / (150f + (i % 5) * 40f));
            int size = 2 + i % 4;
            int color = i % 3 == 0 ? 0x000000 : i % 3 == 1 ? 0x8A2BE2 : 0xD18CFF;
            context.fill((int) r, -size / 2, (int) r + size * 2, size / 2 + 1, argb((int) (230 * fade), color));
            m.popMatrix();
        }

        // dwa ciecia na krzyz
        if (t < 500) {
            int length = (int) (90 * Math.min(1f, t / 150f));
            int alpha = (int) (255 * (1 - t / 500f));
            for (int side = -1; side <= 1; side += 2) {
                m.pushMatrix();
                m.translate(cx, height / 2f);
                m.rotate(side * 0.7f);
                context.fill(-length, -3, length, 3, argb(alpha, 0x8A2BE2));
                context.fill(-length, -1, length, 1, argb(alpha, 0x000000));
                m.popMatrix();
            }
        }

        // napis
        int alpha = Math.max(8, (int) (255 * fade));
        float scale = 2f + 2f * (1 - in);
        m.pushMatrix();
        m.translate(cx, height * 0.62f);
        m.scale(scale, scale);
        context.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer,
                Text.literal(seria > 1 ? "SERIA x" + seria : "ELIMINACJA"), 0, 0, argb(alpha, 0xB455FF));
        m.popMatrix();
        context.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer,
                Text.literal(ofiara), width / 2, (int) (height * 0.62f) + 24, argb(alpha, 0xFFFFFF));
    }

    private static int argb(int a, int rgb) {
        return (a << 24) | rgb;
    }
}
