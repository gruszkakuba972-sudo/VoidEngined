package pl.mojmod.deathscreen;

/** Style ekranu smierci. Mozesz dopisac wlasny w nowej linijce. */
public record DeathStyle(String nazwa, String napis, int kolor, int tlo, int drobinki) {
    // kolory jako RRGGBB; drobinki = -1 oznacza brak
    public static final DeathStyle[] WSZYSTKIE = {
            new DeathStyle("Klasyk", "PADŁEŚ", 0xC8323C, 0x303030, -1),
            new DeathStyle("Otchłań", "POCHŁONIĘTY", 0xB455FF, 0x12001F, 0x8A2BE2),
            new DeathStyle("Lód", "ZAMROŻONY", 0x8FE3FF, 0x0A2540, 0xFFFFFF),
            new DeathStyle("Ogień", "SPALONY", 0xFF8C1A, 0x3A0A00, 0xFFB000),
            new DeathStyle("Toksyna", "ZATRUTY", 0x6BFF55, 0x062B06, 0x4CD137),
            new DeathStyle("Złoto", "POLEGŁEŚ", 0xFFD23C, 0x2E2000, 0xFFE680)
    };

    public static DeathStyle wybrany() {
        return WSZYSTKIE[Config.deathStyle];
    }
}
