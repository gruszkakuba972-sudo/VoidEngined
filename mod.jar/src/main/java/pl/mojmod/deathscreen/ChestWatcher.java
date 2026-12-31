package pl.mojmod.deathscreen;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Items;
import net.minecraft.util.Util;

/** Sprawdza, czy po otwarciu skrzynki / beczki sa w niej jablka. */
public class ChestWatcher {
    private final GenericContainerScreen screen;
    private final long opened = Util.getMeasuringTimeMs();
    private AppleAnimation animation;

    private ChestWatcher(GenericContainerScreen screen) {
        this.screen = screen;
    }

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof GenericContainerScreen chest) {
                ChestWatcher watcher = new ChestWatcher(chest);
                ScreenEvents.afterRender(screen).register((s, context, mouseX, mouseY, delta) ->
                        watcher.render(context, s.width, s.height));
            }
        });
    }

    private void render(DrawContext context, int width, int height) {
        // zawartosc przychodzi z serwera chwile po otwarciu, wiec patrzymy przez 0,5 s
        if (animation == null && Config.appleAnimation && Util.getMeasuringTimeMs() - opened < 500) {
            Inventory inventory = screen.getScreenHandler().getInventory();
            boolean golden = false;
            boolean enchanted = false;
            for (int i = 0; i < inventory.size(); i++) {
                golden |= inventory.getStack(i).isOf(Items.GOLDEN_APPLE);
                enchanted |= inventory.getStack(i).isOf(Items.ENCHANTED_GOLDEN_APPLE);
            }
            if (golden || enchanted) {
                animation = new AppleAnimation(enchanted);
            }
        }
        if (animation != null) {
            animation.render(context, width, height);
        }
    }
}
