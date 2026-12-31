package pl.mojmod.deathscreen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

/** Kosmetyki z czasteczek. Widzisz je tylko Ty, w widoku z F5. */
public final class Cosmetics {
    public static final String[] NAZWY = {
            "BRAK", "AUREOLA", "SKRZYDŁA ANIOŁA", "SKRZYDŁA OGNIA", "SERDUSZKA", "ORBITA DUSZ",
            "KORONA", "SPIRALA", "NUTKI", "ŚLAD GWIAZD"
    };
    private static int tick;

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null || client.world == null || client.isPaused() || p.isDead() || p.isInvisible()) return;
        if (client.options.getPerspective().isFirstPerson()) return;
        tick++;
        switch (Config.cosmetic) {
            case 1 -> {
                for (int i = 0; i < 3; i++) {
                    double a = tick * 0.3 + i * Math.PI * 2 / 3;
                    spawn(client, ParticleTypes.WAX_ON,
                            p.getX() + Math.cos(a) * 0.4, p.getY() + 2.2, p.getZ() + Math.sin(a) * 0.4);
                }
            }
            case 2 -> wings(client, p, ParticleTypes.END_ROD);
            case 3 -> wings(client, p, ParticleTypes.FLAME);
            case 4 -> {
                if (tick % 6 == 0) {
                    spawn(client, ParticleTypes.HEART,
                            p.getX() + Math.sin(tick) * 0.6, p.getY() + 1.8, p.getZ() + Math.cos(tick) * 0.6);
                }
            }
            case 5 -> {
                for (int i = 0; i < 2; i++) {
                    double a = tick * 0.2 + i * Math.PI;
                    spawn(client, ParticleTypes.SOUL_FIRE_FLAME, p.getX() + Math.cos(a) * 0.9,
                            p.getY() + 1.0 + Math.sin(tick * 0.1 + i) * 0.7, p.getZ() + Math.sin(a) * 0.9);
                }
            }
            case 6 -> {
                if (tick % 2 == 0) {
                    for (int i = 0; i < 6; i++) {
                        double a = i * Math.PI / 3 + tick * 0.05;
                        spawnStill(client, ParticleTypes.FLAME, p.getX() + Math.cos(a) * 0.3,
                                p.getY() + 2.1 + (i % 2) * 0.12, p.getZ() + Math.sin(a) * 0.3);
                    }
                }
            }
            case 7 -> {
                double a = tick * 0.4;
                spawn(client, ParticleTypes.END_ROD, p.getX() + Math.cos(a) * 0.8,
                        p.getY() + (tick % 40) / 20.0, p.getZ() + Math.sin(a) * 0.8);
            }
            case 8 -> {
                if (tick % 5 == 0) {
                    spawn(client, ParticleTypes.NOTE,
                            p.getX() + Math.sin(tick) * 0.7, p.getY() + 2.0, p.getZ() + Math.cos(tick) * 0.7);
                }
            }
            case 9 -> {
                if (p.getVelocity().horizontalLengthSquared() > 0.001) {
                    spawn(client, ParticleTypes.END_ROD, p.getX(), p.getY() + 0.15, p.getZ());
                }
            }
            default -> {
            }
        }
    }

    private static void wings(MinecraftClient client, ClientPlayerEntity p, ParticleEffect effect) {
        if (tick % 4 != 0) return;
        double yaw = Math.toRadians(p.bodyYaw);
        double backX = Math.sin(yaw) * 0.35;
        double backZ = -Math.cos(yaw) * 0.35;
        double flap = Math.sin(tick * 0.15) * 0.15;
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 1; i <= 8; i++) {
                double out = i * 0.13 * side;
                double top = 1.3 + Math.sin(i / 8.0 * Math.PI) * 0.5 + i * flap / 8;
                for (int j = 0; j < 2; j++) {
                    spawnStill(client, effect,
                            p.getX() + backX + Math.cos(yaw) * out,
                            p.getY() + top - j * 0.25,
                            p.getZ() + backZ + Math.sin(yaw) * out);
                }
            }
        }
    }

    private static void spawn(MinecraftClient client, ParticleEffect effect, double x, double y, double z) {
        client.world.addParticleClient(effect, x, y, z, 0, 0, 0);
    }

    private static void spawnStill(MinecraftClient client, ParticleEffect effect, double x, double y, double z) {
        var particle = client.particleManager.addParticle(effect, x, y, z, 0, 0, 0);
        if (particle != null) particle.setMaxAge(6); // krotko, zeby skrzydla nie zostawaly w tyle
    }
}
