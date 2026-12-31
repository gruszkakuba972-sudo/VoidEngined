package pl.mojmod.deathscreen;

import net.minecraft.util.Util;

/** Kolory hologramu. ramka = -1 oznacza tecze. */
public record Theme(String nazwa, int ramka, int tlo, int cel) {
    public static final Theme[] WSZYSTKIE = {
            new Theme("Otchłań", 0xB455FF, 0x1C0A33, 0x7A2ACF),
            new Theme("Neon", 0x55E6FF, 0x103A5A, 0x1A7FA8),
            new Theme("Złoto", 0xFFD23C, 0x3A2A05, 0xA87A10),
            new Theme("Toksyczny", 0x6BFF55, 0x0C300C, 0x2E8F22),
            new Theme("Tęcza", -1, 0x151520, 0x55407A)
    };

    public static Theme wybrany() {
        return WSZYSTKIE[Config.theme];
    }

    public int kolorRamki(int przesuniecie) {
        return ramka >= 0 ? ramka : tecza(przesuniecie);
    }

    public static int tecza(int przesuniecie) {
        float h = ((Util.getMeasuringTimeMs() / 8 + przesuniecie) % 360) / 60f;
        int x = (int) (255 * (1 - Math.abs(h % 2 - 1)));
        return switch ((int) h) {
            case 0 -> 0xFF0000 | (x << 8);
            case 1 -> (x << 16) | 0x00FF00;
            case 2 -> 0x00FF00 | x;
            case 3 -> (x << 8) | 0x0000FF;
            case 4 -> (x << 16) | 0x0000FF;
            default -> 0xFF0000 | x;
        };
    }
}
