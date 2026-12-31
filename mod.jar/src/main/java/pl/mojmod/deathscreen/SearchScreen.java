package pl.mojmod.deathscreen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** PulverWeb: wpisujesz haslo, a wyniki otwieraja sie w Twojej przegladarce. */
public class SearchScreen extends Screen {
    private TextFieldWidget pole;

    public SearchScreen() {
        super(Text.literal("§b§lPulver§d§lWeb"));
    }

    @Override
    protected void init() {
        pole = new TextFieldWidget(textRenderer, width / 2 - 100, height / 2 - 20, 200, 20, Text.literal("Szukaj"));
        pole.setMaxLength(100);
        addDrawableChild(pole);
        setInitialFocus(pole);

        addDrawableChild(ButtonWidget.builder(Text.literal("Szukaj w przeglądarce"), b -> {
            String haslo = pole.getText().trim();
            if (!haslo.isEmpty()) {
                open("https://www.google.com/search?safe=active&q="
                        + URLEncoder.encode(haslo, StandardCharsets.UTF_8));
            }
        }).dimensions(width / 2 - 100, height / 2 + 8, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Zamknij"), b -> close())
                .dimensions(width / 2 - 50, height / 2 + 34, 100, 20).build());
    }

    public static void open(String adres) {
        Util.getOperatingSystem().open(URI.create(adres));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 40, 0xFFFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
