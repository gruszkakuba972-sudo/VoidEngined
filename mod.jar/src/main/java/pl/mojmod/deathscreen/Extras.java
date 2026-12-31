package pl.mojmod.deathscreen;

import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;

/** Info na ekranie (FPS, pozycja, zegar, CPS) i wlasne celowniki. */
public final class Extras {
    public static final String[] CELOWNIKI = {"Zwykły", "Kropka", "Krzyż", "Ramka", "Obrót"};
    private static final ArrayDeque<Long> kliki = new ArrayDeque<>();

    public static void register() {
        ClientPreAttackCallback.EVENT.register((client, player, clickCount) -> {
            for (int i = 0; i < clickCount; i++) kliki.add(Util.getMeasuringTimeMs());
            return false;
        });
    }

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity p = client.player;
        if (p == null) return;

        long now = Util.getMeasuringTimeMs();
        while (!kliki.isEmpty() && now - kliki.peek() > 1000) kliki.poll();

        int y = 4;
        if (Config.hudFps) y = linia(context, "FPS: " + client.getCurrentFps(), y);
        if (Config.hudCoords) y = linia(context, "XYZ: " + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ(), y);
        if (Config.hudClock) y = linia(context, LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), y);
        if (Config.hudCps) linia(context, "CPS: " + kliki.size(), y);

        if (Config.crosshair == 0 || !client.options.getPerspective().isFirstPerson()) return;
        int x = context.getScaledWindowWidth() / 2;
        int cy = context.getScaledWindowHeight() / 2;
        int c = 0xFF000000 | Theme.wybrany().kolorRamki(0);
        switch (Config.crosshair) {
            case 1 -> context.fill(x - 1, cy - 1, x + 2, cy + 2, c);
            case 2 -> {
                context.fill(x - 9, cy, x - 3, cy + 1, c);
                context.fill(x + 4, cy, x + 10, cy + 1, c);
                context.fill(x, cy - 9, x + 1, cy - 3, c);
                context.fill(x, cy + 4, x + 1, cy + 10, c);
            }
            case 3 -> {
                context.fill(x - 6, cy - 6, x + 7, cy - 5, c);
                context.fill(x - 6, cy + 6, x + 7, cy + 7, c);
                context.fill(x - 6, cy - 5, x - 5, cy + 6, c);
                context.fill(x + 6, cy - 5, x + 7, cy + 6, c);
            }
            default -> {
                var m = context.getMatrices();
                for (int i = 0; i < 4; i++) {
                    m.pushMatrix();
                    m.translate(x + 0.5f, cy + 0.5f);
                    m.rotate(now / 400f + i * (float) (Math.PI / 2));
                    context.fill(5, -1, 11, 1, c);
                    m.popMatrix();
                }
            }
        }
    }

    private static int linia(DrawContext context, String tekst, int y) {
        MinecraftClient client = MinecraftClient.getInstance();
        int w = client.textRenderer.getWidth(Text.literal(tekst));
        context.fill(2, y - 2, 8 + w, y + 10, 0x90000000);
        context.fill(2, y - 2, 3, y + 10, 0xFF000000 | Theme.wybrany().kolorRamki(y * 6));
        context.drawCenteredTextWithShadow(client.textRenderer, Text.literal(tekst), 5 + w / 2, y, 0xFFFFFFFF);
        return y + 14;
    }
}
