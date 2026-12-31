package pl.mojmod.deathscreen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Alerty jak donejty na streamie, tylko za zabicie bossa. */
public final class BossAlerts {
    private record Boss(String tytul, Item ikona, int kolor, boolean legenda) {}
    private record Alert(Boss boss, int ktory) {}

    private static final long CZAS = 6000;

    private static final Map<Integer, Long> trafione = new HashMap<>();
    private static final Set<Integer> zaliczone = new HashSet<>();
    private static final Map<String, Integer> licznik = new HashMap<>();
    private static final ArrayDeque<Alert> kolejka = new ArrayDeque<>();
    private static Alert aktualny;
    private static long start;
    private static Object swiat;

    // ===== TUTAJ DODASZ WLASNE MOBY =====
    private static Boss bossDla(EntityType<?> type) {
        if (type == EntityType.ENDER_DRAGON) return new Boss("POGROMCA SMOKA!", Items.DRAGON_HEAD, 0xC266FF, true);
        if (type == EntityType.WITHER) return new Boss("WITHER ROZWALONY!", Items.NETHER_STAR, 0xE8E8E8, true);
        if (type == EntityType.WARDEN) return new Boss("WARDEN UCISZONY!", Items.ECHO_SHARD, 0x35E0D0, true);
        if (type == EntityType.ELDER_GUARDIAN) return new Boss("STRAŻNIK PADŁ!", Items.PRISMARINE_CRYSTALS, 0x66CCAA, false);
        if (type == EntityType.GHAST) return new Boss("GHAST ZESTRZELONY!", Items.GHAST_TEAR, 0xFF8888, false);
        return null;
    }

    public static void tick(MinecraftClient client) {
        if (client.world == null || client.player == null) {
            swiat = null;
            kolejka.clear();
            aktualny = null;
            return;
        }
        if (swiat != client.world) { // nowy swiat albo wymiar
            swiat = client.world;
            trafione.clear();
            zaliczone.clear();
        }
        long now = Util.getMeasuringTimeMs();
        for (Entity entity : client.world.getEntities()) {
            if (!(entity instanceof LivingEntity mob)) continue;
            Boss boss = bossDla(mob.getType());
            boolean gracz = mob instanceof PlayerEntity;
            if (mob == client.player || mob instanceof ArmorStandEntity) continue;
            // po odrodzeniu gracz ma to samo ID, wiec mozna go zaliczyc jeszcze raz
            if (!mob.isDead()) zaliczone.remove(mob.getId());

            DamageSource source = mob.getRecentDamageSource();
            if (source != null && source.getAttacker() != null) {
                if (source.getAttacker() == client.player) trafione.put(mob.getId(), now);
                else trafione.remove(mob.getId());
            }

            Long hit = trafione.get(mob.getId());
            // smok umiera dlugo, dlatego az 60 sekund
            if (mob.isDead() && hit != null && now - hit < 60000 && zaliczone.add(mob.getId())) {
                if (boss != null && Config.bossAlerts) {
                    show(boss);
                } else if (Config.killMode == 2 || (Config.killMode == 1 && gracz)) {
                    KillAnimation.play(mob.getName().getString());
                    KillAnimation.burst(client, mob);
                }
            }
        }
    }

    private static void show(Boss boss) {
        int ktory = licznik.merge(boss.tytul(), 1, Integer::sum);
        kolejka.add(new Alert(boss, ktory));
    }

    public static void preview(EntityType<?> type) {
        show(bossDla(type));
    }

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        long now = Util.getMeasuringTimeMs();
        if (aktualny == null || now - start > CZAS) {
            aktualny = kolejka.poll();
            if (aktualny == null) return;
            start = now;
            if (client.player != null) {
                client.player.playSound(aktualny.boss().legenda()
                        ? SoundEvents.UI_TOAST_CHALLENGE_COMPLETE
                        : SoundEvents.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
            }
        }
        long t = now - start;
        Boss boss = aktualny.boss();
        int width = context.getScaledWindowWidth();
        int cx = width / 2;

        // wjazd z gory, na koniec wyjazd
        float in = Math.min(1f, t / 500f);
        float out = Math.max(0f, (t - (CZAS - 500)) / 500f);
        float u = in - 1f;
        float pop = 1f + 2.7f * u * u * u + 1.7f * u * u;
        int y = (int) (-90 + 100 * pop - 110 * out * out);

        // konfetti
        int[] kolory = {0xFFFF5555, 0xFF55FF55, 0xFF5599FF, 0xFFFFD23C, 0xFFFF55FF};
        int ile = boss.legenda() ? 120 : 50;
        int height = context.getScaledWindowHeight();
        for (int i = 0; i < ile; i++) {
            int px = (int) ((i * 131L) % Math.max(1, width) + Math.sin(t / 200.0 + i) * 8);
            int py = (int) (t / 1000f * (50 + (i * 29) % 90) - (i * 17) % 120);
            if (py < height) context.fill(px, py, px + 3, py + 5, kolory[i % kolory.length]);
        }

        // baner z migajaca ramka
        int ramka = (t / 200) % 2 == 0 ? 0xFF000000 | boss.kolor() : 0xFFFFD23C;
        context.fill(cx - 122, y - 2, cx + 122, y + 58, ramka);
        context.fill(cx - 120, y, cx + 120, y + 56, 0xF0141420);

        ItemStack ikona = new ItemStack(boss.ikona());
        var m = context.getMatrices();
        for (int side = -1; side <= 1; side += 2) {
            m.pushMatrix();
            m.translate(cx + side * 98f, y + 28f);
            m.rotate((float) Math.sin(t / 150.0) * 0.4f * side);
            m.scale(2f, 2f);
            context.drawItem(ikona, -8, -8);
            m.popMatrix();
        }

        context.drawCenteredTextWithShadow(client.textRenderer, Text.literal(boss.tytul()),
                cx, y + 12, 0xFF000000 | boss.kolor());
        String nick = client.player == null ? "Ty" : client.player.getName().getString();
        context.drawCenteredTextWithShadow(client.textRenderer,
                Text.literal(nick + " (x" + aktualny.ktory() + ")"), cx, y + 32, 0xFFFFFFFF);

        // pasek czasu
        int pasek = (int) (240 * (1f - t / (float) CZAS));
        context.fill(cx - 120, y + 53, cx - 120 + pasek, y + 56, ramka);
    }
}
