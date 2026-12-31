package pl.mojmod.deathscreen;

import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

/**
 * Hologram stojacy w swiecie przed graczem. Punkty 3D sa przeliczane na ekran,
 * a lewy klik w kafelek, na ktory celujesz, uruchamia jego akcje.
 */
public final class Hologram {
    record Kafelek(double u, double v, int w, String nazwa, int kolor, Runnable akcja) {
        Kafelek(double u, double v, int w, String nazwa, Runnable akcja) {
            this(u, v, w, nazwa, 0, akcja);
        }
    }

    private static final double ODLEGLOSC = 2.5;
    private static final String[] ZAKLADKI = {"Testy", "Skin", "Śmierć", "HUD", "Motyw", "Opcje", "Telefon"};

    private static boolean otwarty;
    private static Vec3d srodek;
    private static Vec3d prawo;
    private static Vec3d oko;
    private static int zakladka;
    private static long otwarto;
    private static long ostatniRysunek;
    private static Kafelek celowany;
    private static String ostatniCel = "";
    private static AppleAnimation jablko;
    private static long klik;

    public static void register() {
        ClientPreAttackCallback.EVENT.register((client, player, clickCount) -> {
            // klik liczy sie tylko, gdy hologram byl przed chwila widoczny
            if (!otwarty || celowany == null || client.currentScreen != null
                    || Util.getMeasuringTimeMs() - ostatniRysunek > 200) {
                return false;
            }
            if (clickCount > 0) {
                player.playSound(SoundEvents.BLOCK_BEACON_DEACTIVATE, 0.6f, 2.0f);
                klik = Util.getMeasuringTimeMs();
                celowany.akcja().run();
            }
            return true; // nie niszcz blokow i nie bij przez hologram
        });
    }

    public static void toggle(MinecraftClient client) {
        if (otwarty) {
            otwarty = false;
            return;
        }
        ClientPlayerEntity p = client.player;
        if (p == null) return;
        double yaw = Math.toRadians(p.getYaw());
        oko = p.getEyePos();
        prawo = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
        srodek = oko.add(-Math.sin(yaw) * ODLEGLOSC, 0, Math.cos(yaw) * ODLEGLOSC);
        otwarto = Util.getMeasuringTimeMs();
        otwarty = true;
        p.playSound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 0.3f, 2.0f);
    }

    public static void tick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.player.isDead()
                || (otwarty && client.player.getEyePos().distanceTo(oko) > 4)) {
            otwarty = false;
        }
    }

    public static void render(DrawContext context, float tickProgress) {
        MinecraftClient client = MinecraftClient.getInstance();
        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();
        celowany = null;

        if (jablko != null) {
            jablko.render(context, width, height);
        }

        ClientPlayerEntity p = client.player;
        if (!otwarty || p == null || client.currentScreen != null
                || !client.options.getPerspective().isFirstPerson()) {
            return;
        }
        long now = Util.getMeasuringTimeMs();
        ostatniRysunek = now;

        Vec3d kamera = p.getCameraPosVec(tickProgress);
        Vec3d przod = p.getRotationVec(tickProgress);
        double yaw = Math.toRadians(p.getYaw(tickProgress));
        Vec3d bok = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
        Vec3d gora = bok.crossProduct(przod);
        double ogniskowa = height / 2.0 / Math.tan(Math.toRadians(client.options.getFov().getValue()) / 2);

        // obudowa telefonu pod ikonami
        if (zakladka == 6) {
            Vec3d d = srodek.add(0, -0.04, 0).subtract(kamera);
            double z = d.dotProduct(przod);
            if (z >= 0.2) {
                var m = context.getMatrices();
                m.pushMatrix();
                m.translate((float) (width / 2.0 + d.dotProduct(bok) / z * ogniskowa),
                        (float) (height / 2.0 - d.dotProduct(gora) / z * ogniskowa));
                float skala = (float) (ogniskowa / z / 100.0);
                m.scale(skala, skala);
                Phone.rysuj(context);
                m.popMatrix();
            }
        }

        // gwiezdny pyl krazacy wokol hologramu
        for (int i = 0; i < 70; i++) {
            double a = now / 2500.0 + i * 0.77;
            Vec3d d = srodek.add(prawo.multiply(Math.cos(a) * (1.35 + i % 5 * 0.1)))
                    .add(0, Math.sin(a * 1.7 + i) * 1.1, 0).subtract(kamera);
            double z = d.dotProduct(przod);
            if (z < 0.2) continue;
            int x = (int) (width / 2.0 + d.dotProduct(bok) / z * ogniskowa);
            int y = (int) (height / 2.0 - d.dotProduct(gora) / z * ogniskowa);
            int s = 1 + i % 3;
            context.fill(x, y, x + s, y + s, 0xB0000000 | Theme.wybrany().kolorRamki(i * 5));
        }

        Theme motyw = Theme.wybrany();
        List<Kafelek> kafelki = kafelki();
        for (int i = 0; i < kafelki.size(); i++) {
            Kafelek k = kafelki.get(i);
            double falowanie = Math.sin(now / 500.0) * 0.02;
            Vec3d d = srodek.add(prawo.multiply(k.u())).add(0, k.v() + falowanie, 0).subtract(kamera);
            double z = d.dotProduct(przod);
            if (z < 0.2) continue;
            float x = (float) (width / 2.0 + d.dotProduct(bok) / z * ogniskowa);
            float y = (float) (height / 2.0 - d.dotProduct(gora) / z * ogniskowa);
            float skala = (float) (ogniskowa / z / 100.0); // 100 jednostek = 1 blok

            // kafelki rozkladaja sie po kolei
            float open = Math.max(0f, Math.min(1f, (now - otwarto - i * 45) / 250f));
            if (open <= 0) continue;

            boolean cel = k.akcja() != null && Math.abs(width / 2f - x) <= k.w() / 2f * skala
                    && Math.abs(height / 2f - y) <= 13 * skala;
            if (cel) {
                celowany = k;
                if (!k.nazwa().equals(ostatniCel)) {
                    ostatniCel = k.nazwa();
                    p.playSound(SoundEvents.BLOCK_BEACON_DEACTIVATE, 0.2f, 1.8f);
                }
            }

            int half = k.w() / 2;
            var m = context.getMatrices();
            m.pushMatrix();
            m.translate(x, y);
            float powieksz = cel ? 1.1f : 1f;
            m.scale(skala * powieksz, skala * open * powieksz);
            if (k.akcja() == null) {
                context.drawCenteredTextWithShadow(client.textRenderer, Text.literal(k.nazwa()), 0, -4, 0xFFE8FBFF);
                m.popMatrix();
                continue;
            }
            context.fill(-half, -13, half, 13, cel ? 0xD0000000 | motyw.cel() : k.kolor() != 0 ? 0xD0000000 | k.kolor() : 0x90000000 | motyw.tlo());
            int ramka = cel ? 0xFFFFFFFF : 0xE0000000 | motyw.kolorRamki(i * 25);
            if (cel) {
                // poswiata i narozniki celownicze
                context.fill(-half - 3, -16, half + 3, 16, 0x30000000 | motyw.kolorRamki(i * 25));
                for (int sx = -1; sx <= 1; sx += 2) {
                    for (int sy = -1; sy <= 1; sy += 2) {
                        int cx = sx * (half + 5);
                        int cy = sy * 18;
                        context.fill(Math.min(cx, cx - sx * 8), cy - 1, Math.max(cx, cx - sx * 8), cy + 1, 0xFFFFFFFF);
                        context.fill(cx - 1, Math.min(cy, cy - sy * 8), cx + 1, Math.max(cy, cy - sy * 8), 0xFFFFFFFF);
                    }
                }
            }
            context.fill(-half, -13, half, -12, ramka);
            context.fill(-half, 12, half, 13, ramka);
            context.fill(-half, -13, -half + 1, 13, ramka);
            context.fill(half - 1, -13, half, 13, ramka);
            // przesuwajaca sie linia skanowania
            int linia = -12 + (int) ((now / 40 + i * 5) % 24);
            context.fill(-half + 1, linia, half - 1, linia + 1, 0x40000000 | motyw.kolorRamki(0));
            context.drawCenteredTextWithShadow(client.textRenderer, Text.literal(k.nazwa()), 0, -4, 0xFFE8FBFF);
            Item ikona = ikona(k.nazwa());
            if (ikona != null) {
                context.drawItem(new ItemStack(ikona), -half + 4, -8);
            }
            m.popMatrix();
        }

        // fala po kliknieciu
        long fala = now - klik;
        if (fala < 350) {
            int r = 4 + (int) (fala / 8);
            int c = ((int) (255 * (1 - fala / 350f)) << 24) | motyw.kolorRamki(0);
            int cx = width / 2;
            int cy = height / 2;
            context.fill(cx - r, cy - r, cx + r, cy - r + 2, c);
            context.fill(cx - r, cy + r - 2, cx + r, cy + r, c);
            context.fill(cx - r, cy - r + 2, cx - r + 2, cy + r - 2, c);
            context.fill(cx + r - 2, cy - r + 2, cx + r, cy + r - 2, c);
        }
    }

    private static Item ikona(String nazwa) {
        return switch (nazwa) {
            case "Złote jabłko" -> Items.GOLDEN_APPLE;
            case "Zaczarowane" -> Items.ENCHANTED_GOLDEN_APPLE;
            case "Alert: smok" -> Items.DRAGON_HEAD;
            case "Alert: wither" -> Items.NETHER_STAR;
            case "Alert: ghast" -> Items.GHAST_TEAR;
            case "Zabójstwo" -> Items.DIAMOND_SWORD;
            case "Ekran śmierci" -> Items.SKELETON_SKULL;
            case "§6Fajerwerki" -> Items.FIREWORK_ROCKET;
            default -> null;
        };
    }

    private static List<Kafelek> kafelki() {
        List<Kafelek> lista = new ArrayList<>();
        // telefon zajmuje caly hologram
        if (zakladka == 6) {
            Phone.kafelki(lista, () -> {
                zakladka = 0;
                otwarto = Util.getMeasuringTimeMs();
            });
            lista.add(new Kafelek(0, -1.3, 70, "§cZamknij", () -> otwarty = false));
            return lista;
        }
        // zakladki w dwoch rzedach: 4 + 3
        for (int i = 0; i < ZAKLADKI.length; i++) {
            int numer = i;
            String nazwa = i == zakladka ? "§f§l" + ZAKLADKI[i] : ZAKLADKI[i];
            double u = i < 4 ? -0.87 + i * 0.58 : -0.58 + (i - 4) * 0.58;
            lista.add(new Kafelek(u, i < 4 ? 0.8 : 0.52, 54, nazwa, () -> {
                zakladka = numer;
                otwarto = Util.getMeasuringTimeMs();
            }));
        }
        int start = lista.size();
        switch (zakladka) {
            case 0 -> {
                dodaj(lista, start, "Złote jabłko", () -> jablko = new AppleAnimation(false));
                dodaj(lista, start, "Zaczarowane", () -> jablko = new AppleAnimation(true));
                dodaj(lista, start, "Alert: smok", () -> BossAlerts.preview(EntityType.ENDER_DRAGON));
                dodaj(lista, start, "Alert: wither", () -> BossAlerts.preview(EntityType.WITHER));
                dodaj(lista, start, "Alert: ghast", () -> BossAlerts.preview(EntityType.GHAST));
                dodaj(lista, start, "Zabójstwo", () -> KillAnimation.play("Testowy Zombie"));
                dodaj(lista, start, "Ekran śmierci", Hologram::testSmierci);
                dodaj(lista, start, "§6Fajerwerki", Fireworks::play);
                dodaj(lista, start, "Alert: warden", () -> BossAlerts.preview(EntityType.WARDEN));
                dodaj(lista, start, "Alert: strażnik", () -> BossAlerts.preview(EntityType.ELDER_GUARDIAN));
            }
            case 1 -> {
                for (int i = 0; i < Cosmetics.NAZWY.length; i++) {
                    int numer = i;
                    dodaj(lista, start, zaznacz(Config.cosmetic == i, Cosmetics.NAZWY[i]), () -> Config.cosmetic = numer);
                }
            }
            case 2 -> {
                for (int i = 0; i < DeathStyle.WSZYSTKIE.length; i++) {
                    int numer = i;
                    dodaj(lista, start, zaznacz(Config.deathStyle == i, DeathStyle.WSZYSTKIE[i].nazwa()),
                            () -> Config.deathStyle = numer);
                }
                dodaj(lista, start, "▶ Test wybranej", Hologram::testSmierci);
            }
            case 3 -> {
                dodaj(lista, start, "FPS: " + onOff(Config.hudFps), () -> Config.hudFps = !Config.hudFps);
                dodaj(lista, start, "Pozycja: " + onOff(Config.hudCoords), () -> Config.hudCoords = !Config.hudCoords);
                dodaj(lista, start, "Zegar: " + onOff(Config.hudClock), () -> Config.hudClock = !Config.hudClock);
                dodaj(lista, start, "CPS: " + onOff(Config.hudCps), () -> Config.hudCps = !Config.hudCps);
                for (int i = 0; i < Extras.CELOWNIKI.length; i++) {
                    int numer = i;
                    dodaj(lista, start, zaznacz(Config.crosshair == i, "⌖ " + Extras.CELOWNIKI[i]),
                            () -> Config.crosshair = numer);
                }
            }
            case 4 -> {
                for (int i = 0; i < Theme.WSZYSTKIE.length; i++) {
                    int numer = i;
                    dodaj(lista, start, zaznacz(Config.theme == i, Theme.WSZYSTKIE[i].nazwa()), () -> Config.theme = numer);
                }
            }
            case 5 -> {
                dodaj(lista, start, "Śmierć: " + onOff(Config.deathScreen), () -> Config.deathScreen = !Config.deathScreen);
                dodaj(lista, start, "Jabłka: " + onOff(Config.appleAnimation),
                        () -> Config.appleAnimation = !Config.appleAnimation);
                dodaj(lista, start, "Alerty: " + onOff(Config.bossAlerts), () -> Config.bossAlerts = !Config.bossAlerts);
                String[] tryby = {"§cWYŁ", "§eGRACZE", "§aWSZYSTKO"};
                dodaj(lista, start, "Kille: " + tryby[Config.killMode],
                        () -> Config.killMode = (Config.killMode + 1) % 3);
            }
            default -> {
            }
        }
        lista.add(new Kafelek(0, 1.1, 150, "§d§l✦ VOIDENGINE ✦", 0, null));
        lista.add(new Kafelek(0, -1.14, 70, "§cZamknij", () -> otwarty = false));
        return lista;
    }

    private static void dodaj(List<Kafelek> lista, int start, String nazwa, Runnable akcja) {
        int i = lista.size() - start;
        lista.add(new Kafelek(i % 2 == 0 ? -0.6 : 0.6, 0.22 - i / 2 * 0.27, 112, nazwa, () -> {
            akcja.run();
            Config.save();
        }));
    }

    private static void testSmierci() {
        CinematicDeathScreen.reset();
        MinecraftClient.getInstance().setScreen(new CinematicDeathScreen(true));
    }

    private static String zaznacz(boolean wybrane, String nazwa) {
        return wybrane ? "§a✔ " + nazwa : nazwa;
    }

    private static String onOff(boolean value) {
        return value ? "§aWŁ" : "§cWYŁ";
    }
}
