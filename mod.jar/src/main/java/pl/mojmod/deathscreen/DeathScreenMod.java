package pl.mojmod.deathscreen;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class DeathScreenMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        ChestWatcher.register();
        Hologram.register();
        Extras.register();
        HudElementRegistry.addLast(Identifier.of("deathscreen", "boss_alerts"),
                (context, tickCounter) -> {
                    Extras.render(context);
                    Hologram.render(context, tickCounter.getTickProgress(true));
                    Fireworks.render(context);
                    BossAlerts.render(context);
                    KillAnimation.render(context);
                });

        KeyBinding menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.deathscreen.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_DOWN, KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            BossAlerts.tick(client);
            Cosmetics.tick(client);
            Hologram.tick(client);

            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    Hologram.toggle(client);
                }
            }

            if (client.currentScreen instanceof CinematicDeathScreen s && s.isPreview()) {
                return;
            }
            if (client.player == null || !client.player.isDead()) {
                // gracz zyje: zamknij nasz ekran i wyzeruj animacje
                CinematicDeathScreen.reset();
                if (client.currentScreen instanceof CinematicDeathScreen) {
                    client.setScreen(null);
                }
            } else if (Config.deathScreen && client.currentScreen instanceof DeathScreen) {
                // podmien zwykly ekran smierci na nasz
                client.setScreen(new CinematicDeathScreen(false));
            }
        });
    }
}
