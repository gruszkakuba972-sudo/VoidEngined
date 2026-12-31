package pl.mojmod.deathscreen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Util;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** PulverPhone: duzy telefon w hologramie. */
public final class Phone {
    private enum Ekran {
        START, GOOGLE, WEB, PYTANIA, SKLEP, SNAKE, KOLKO, KALKULATOR,
        STOPER, REFLEKS, POGODA, KLIKACZ, KOSTKA, ZGADNIJ
    }

    private record Apka(String nazwa, Ekran ekran, int kolor) {}

    private static final Apka[] STALE = {
            new Apka("Google", Ekran.GOOGLE, 0x2B5FD9),
            new Apka("PulverWeb", Ekran.WEB, 0x137A7A),
            new Apka("★ AppStar", Ekran.SKLEP, 0xA82A6E),
            new Apka("Snake", Ekran.SNAKE, 0x2E7D32),
            new Apka("O i X", Ekran.KOLKO, 0x8A4B12),
            new Apka("Liczydło", Ekran.KALKULATOR, 0x333344)
    };
    private static final Apka[] SKLEPOWE = {
            new Apka("Stoper", Ekran.STOPER, 0x555566),
            new Apka("Refleks", Ekran.REFLEKS, 0xB3261E),
            new Apka("Pogoda", Ekran.POGODA, 0x1F7FB8),
            new Apka("Klikacz", Ekran.KLIKACZ, 0x3E8E41),
            new Apka("Kostka", Ekran.KOSTKA, 0x5B2AA8),
            new Apka("Zgadnij", Ekran.ZGADNIJ, 0x1F5FA8)
    };
    private static final String[][] PYTANIA = {
            {"Jak zrobić TNT?", "5 prochu + 4 piasku"},
            {"Gdzie diamenty?", "Najwięcej około Y -59"},
            {"Jak na withera?", "Miecz z Pogromcą V"},
            {"Jak zrobić beacon?", "3 obsydian, gwiazda, 5 szkła"},
            {"Jak oswoić wilka?", "Daj mu kości"},
            {"Portal do Netheru?", "Ramka z obsydianu 4x5"}
    };
    private static final String[] TAPETY = {"Noc", "Fiolet", "Ocean", "Las"};
    private static final int[] TLA = {0x0B0F1E, 0x200A38, 0x06283D, 0x0A2814};
    private static final int SZARY = 0x333344;
    private static final int SZER = 12;
    private static final int WYS = 9;

    private static final Random LOS = new Random();
    private static final boolean[] pobrane = new boolean[SKLEPOWE.length];
    private static Ekran ekran = Ekran.START;
    private static int tapeta;
    private static int pytanie = -1;
    private static int strona;
    private static int punkty;
    private static int oczka = 1;
    private static int typ = 5;
    private static int sekret = 1 + LOS.nextInt(10);
    private static String podpowiedz = "Liczba od 1 do 10";

    // kalkulator
    private static String wpis = "0";
    private static double pamiec;
    private static char dzialanie = ' ';
    private static boolean nowaLiczba = true;

    // kolko i krzyzyk: 0 puste, 1 gracz, 2 bot
    private static final int[] plansza = new int[9];
    private static final int[][] LINIE = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8}, {0, 3, 6}, {1, 4, 7}, {2, 5, 8}, {0, 4, 8}, {2, 4, 6}
    };

    // snake: pole = y * SZER + x
    private static final List<Integer> waz = new ArrayList<>();
    private static int kierunekX = 1, kierunekY = 0, ruchX = 1, ruchY = 0;
    private static int jedzenie;
    private static boolean koniec;
    private static long ostatniRuch;

    // stoper i refleks
    private static long stoperStart, stoperSuma;
    private static boolean stoperDziala;
    private static long zielonyOd;
    private static boolean czeka;
    private static String wynikRefleksu = "Naciśnij Start";

    public static void kafelki(List<Hologram.Kafelek> l, Runnable menu) {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        int bateria = p == null ? 100 : (int) (100 * p.getHealth() / p.getMaxHealth());
        String godzina = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        napis(l, 0.82, godzina + "   5G   §a" + bateria + "%");

        switch (ekran) {
            case START -> {
                napis(l, 0.6, "§b§lPulverPhone");
                int miejsce = 0;
                for (Apka apka : STALE) ikona(l, miejsce++, apka);
                for (int i = 0; i < SKLEPOWE.length; i++) {
                    if (pobrane[i]) ikona(l, miejsce++, SKLEPOWE[i]);
                }
            }
            case GOOGLE -> {
                napis(l, 0.6, "§lGoogle");
                szeroki(l, 0.3, "Otwórz Google ↗", 0x2B5FD9, () -> SearchScreen.open("https://www.google.com/"));
                szeroki(l, 0.0, "✎ Wpisz i szukaj", 0x2B5FD9,
                        () -> MinecraftClient.getInstance().setScreen(new SearchScreen()));
                napis(l, -0.3, "Otwiera się w przeglądarce");
            }
            case WEB -> {
                napis(l, 0.6, "§b§lPulver§d§lWeb");
                szeroki(l, 0.3, "Pytania o Minecraft", SZARY, () -> {
                    pytanie = -1;
                    ekran = Ekran.PYTANIA;
                });
                szeroki(l, 0.0, "Pobierz Roblox ↗", 0xA82A6E,
                        () -> SearchScreen.open("https://www.roblox.com/download"));
                szeroki(l, -0.3, "Minecraft Wiki ↗", 0x137A7A,
                        () -> SearchScreen.open("https://minecraft.wiki/"));
            }
            case PYTANIA -> {
                napis(l, 0.6, "Pytania");
                if (pytanie < 0) {
                    for (int i = 0; i < 3; i++) {
                        int numer = strona * 3 + i;
                        szeroki(l, 0.3 - i * 0.3, PYTANIA[numer][0], SZARY, () -> pytanie = numer);
                    }
                    szeroki(l, -0.6, "Następne ▶", 0x137A7A, () -> strona = (strona + 1) % (PYTANIA.length / 3));
                } else {
                    napis(l, 0.2, PYTANIA[pytanie][0]);
                    napis(l, -0.1, "§a" + PYTANIA[pytanie][1]);
                    szeroki(l, -0.45, "Wróć", 0x137A7A, () -> pytanie = -1);
                }
            }
            case SKLEP -> {
                napis(l, 0.6, "§d§l★ AppStar");
                for (int i = 0; i < SKLEPOWE.length; i++) {
                    int numer = i;
                    przycisk(l, i % 2 == 0 ? -0.46 : 0.46, 0.32 - i / 2 * 0.29, 86,
                            (pobrane[i] ? "§c- " : "§a+ ") + SKLEPOWE[i].nazwa(), SKLEPOWE[i].kolor(),
                            () -> pobrane[numer] = !pobrane[numer]);
                }
                szeroki(l, -0.57, "Tapeta: " + TAPETY[tapeta], SZARY, () -> tapeta = (tapeta + 1) % TAPETY.length);
            }
            case SNAKE -> {
                if (waz.isEmpty()) nowaGra();
                krok();
                napis(l, 0.68, koniec ? "§cKoniec! " + (waz.size() - 3) + " pkt" : "§aPunkty: " + (waz.size() - 3));
                przycisk(l, 0, -0.38, 40, "▲", SZARY, () -> skrec(0, -1));
                przycisk(l, -0.46, -0.66, 40, "◀", SZARY, () -> skrec(-1, 0));
                przycisk(l, 0, -0.66, 40, "▼", SZARY, () -> skrec(0, 1));
                przycisk(l, 0.46, -0.66, 40, "▶", SZARY, () -> skrec(1, 0));
                przycisk(l, 0.7, -0.38, 40, "Nowa", 0x2E7D32, Phone::nowaGra);
            }
            case KOLKO -> {
                int kto = wygrany();
                napis(l, 0.6, kto == 1 ? "§aWygrałeś!" : kto == 2 ? "§cBot wygrał" : pelna() ? "Remis" : "Twój ruch (X)");
                for (int i = 0; i < 9; i++) {
                    int pole = i;
                    String znak = plansza[i] == 1 ? "§a§lX" : plansza[i] == 2 ? "§c§lO" : " ";
                    przycisk(l, (i % 3 - 1) * 0.44, 0.3 - i / 3 * 0.29, 40, znak, SZARY, () -> ruch(pole));
                }
                szeroki(l, -0.57, "Od nowa", 0x8A4B12, () -> java.util.Arrays.fill(plansza, 0));
            }
            case KALKULATOR -> {
                napis(l, 0.6, "§e§l" + wpis);
                String klawisze = "789/456*123-C0=+";
                for (int i = 0; i < klawisze.length(); i++) {
                    char znak = klawisze.charAt(i);
                    przycisk(l, -0.69 + i % 4 * 0.46, 0.3 - i / 4 * 0.29, 40, String.valueOf(znak), SZARY,
                            () -> klawisz(znak));
                }
            }
            case STOPER -> {
                long ms = stoperSuma + (stoperDziala ? Util.getMeasuringTimeMs() - stoperStart : 0);
                napis(l, 0.6, "Stoper");
                napis(l, 0.25, "§e§l" + ms / 60000 + ":" + pad(ms / 1000 % 60) + "." + ms / 100 % 10);
                szeroki(l, -0.1, stoperDziala ? "Stop" : "Start", 0x555566, () -> {
                    long teraz = Util.getMeasuringTimeMs();
                    if (stoperDziala) stoperSuma += teraz - stoperStart;
                    else stoperStart = teraz;
                    stoperDziala = !stoperDziala;
                });
                szeroki(l, -0.4, "Zeruj", SZARY, () -> {
                    stoperSuma = 0;
                    stoperDziala = false;
                });
            }
            case REFLEKS -> {
                boolean zielony = czeka && Util.getMeasuringTimeMs() >= zielonyOd;
                napis(l, 0.6, "Refleks");
                napis(l, 0.25, wynikRefleksu);
                szeroki(l, -0.15, zielony ? "§a§lKLIKNIJ!" : czeka ? "Czekaj..." : "Start",
                        zielony ? 0x1FA83A : 0xB3261E, Phone::refleks);
            }
            case POGODA -> {
                MinecraftClient client = MinecraftClient.getInstance();
                napis(l, 0.6, "Pogoda w świecie");
                if (client.world != null && p != null) {
                    String pogoda = client.world.isThundering() ? "§eBurza"
                            : client.world.isRaining() ? "§bDeszcz / śnieg" : "§6Bezchmurnie";
                    napis(l, 0.2, pogoda);
                    napis(l, -0.1, "Jesteś na wysokości " + p.getBlockY());
                }
            }
            case KLIKACZ -> {
                napis(l, 0.6, "Klikacz");
                napis(l, 0.25, "§eWynik: " + punkty);
                szeroki(l, -0.15, "KLIKNIJ!", 0x3E8E41, () -> punkty++);
            }
            case KOSTKA -> {
                napis(l, 0.6, "Kostka");
                napis(l, 0.25, "§eWypadło: " + oczka);
                szeroki(l, -0.15, "Rzuć", 0x5B2AA8, () -> oczka = 1 + LOS.nextInt(6));
            }
            case ZGADNIJ -> {
                napis(l, 0.6, "Zgadnij");
                napis(l, 0.3, podpowiedz);
                przycisk(l, -0.5, 0.0, 40, "-", 0x1F5FA8, () -> typ = Math.max(1, typ - 1));
                l.add(new Hologram.Kafelek(0, 0.0, 40, "§e" + typ, 0, null));
                przycisk(l, 0.5, 0.0, 40, "+", 0x1F5FA8, () -> typ = Math.min(10, typ + 1));
                szeroki(l, -0.35, "Sprawdź", 0x1F5FA8, Phone::sprawdz);
            }
        }

        przycisk(l, -0.46, -0.9, 80, "◀ Menu", 0x55407A, menu);
        przycisk(l, 0.46, -0.9, 80, "⌂ Start", SZARY, () -> ekran = Ekran.START);
    }

    /** Obudowa i plansza Snake'a. Srodek telefonu to punkt (0, 0). */
    public static void rysuj(DrawContext context) {
        context.fill(-100, -100, 100, 108, 0xF0000000 | Theme.wybrany().kolorRamki(0));
        context.fill(-97, -97, 97, 105, 0xF0000000 | TLA[tapeta]);
        context.fill(-24, -96, 24, -92, 0xFF333A55);
        context.fill(-30, 101, 30, 103, 0x90FFFFFF);

        if (ekran != Ekran.SNAKE || waz.isEmpty()) return;
        int x0 = -60;
        int y0 = -62;
        context.fill(x0 - 2, y0 - 2, x0 + SZER * 10 + 2, y0 + WYS * 10 + 2, 0xFF2E7D32);
        context.fill(x0, y0, x0 + SZER * 10, y0 + WYS * 10, 0xFF04140A);
        for (int i = 0; i < waz.size(); i++) {
            int pole = waz.get(i);
            int x = x0 + pole % SZER * 10;
            int y = y0 + pole / SZER * 10;
            context.fill(x + 1, y + 1, x + 9, y + 9, i == 0 ? 0xFFB9FF6B : 0xFF4CD137);
        }
        int fx = x0 + jedzenie % SZER * 10;
        int fy = y0 + jedzenie / SZER * 10;
        context.fill(fx + 2, fy + 2, fx + 8, fy + 8, 0xFFFF4444);
    }

    private static void nowaGra() {
        waz.clear();
        waz.add(4 * SZER + 4);
        waz.add(4 * SZER + 3);
        waz.add(4 * SZER + 2);
        kierunekX = ruchX = 1;
        kierunekY = ruchY = 0;
        koniec = false;
        jedzenie = 4 * SZER + 8;
        ostatniRuch = Util.getMeasuringTimeMs() + 1000;
    }

    private static void skrec(int x, int y) {
        if (x != -ruchX || y != -ruchY) {
            kierunekX = x;
            kierunekY = y;
        }
    }

    private static void krok() {
        long teraz = Util.getMeasuringTimeMs();
        if (koniec || teraz - ostatniRuch < 650) return;
        ostatniRuch = teraz;
        ruchX = kierunekX;
        ruchY = kierunekY;
        // wyjscie za krawedz przenosi na druga strone
        int x = Math.floorMod(waz.get(0) % SZER + ruchX, SZER);
        int y = Math.floorMod(waz.get(0) / SZER + ruchY, WYS);
        int nowe = y * SZER + x;
        if (waz.contains(nowe)) {
            koniec = true;
            return;
        }
        waz.add(0, nowe);
        if (nowe == jedzenie) {
            do {
                jedzenie = LOS.nextInt(SZER * WYS);
            } while (waz.contains(jedzenie));
        } else {
            waz.remove(waz.size() - 1);
        }
    }

    private static void ruch(int pole) {
        if (plansza[pole] != 0 || wygrany() != 0) return;
        plansza[pole] = 1;
        if (wygrany() != 0 || pelna()) return;
        int cel = domykajace(2);
        if (cel < 0) cel = domykajace(1);
        if (cel < 0 && plansza[4] == 0) cel = 4;
        while (cel < 0 || plansza[cel] != 0) cel = LOS.nextInt(9);
        plansza[cel] = 2;
    }

    private static int domykajace(int kto) {
        for (int[] linia : LINIE) {
            int ile = 0;
            int wolne = -1;
            for (int pole : linia) {
                if (plansza[pole] == kto) ile++;
                else if (plansza[pole] == 0) wolne = pole;
            }
            if (ile == 2 && wolne >= 0) return wolne;
        }
        return -1;
    }

    private static int wygrany() {
        for (int[] s : LINIE) {
            if (plansza[s[0]] != 0 && plansza[s[0]] == plansza[s[1]] && plansza[s[1]] == plansza[s[2]]) {
                return plansza[s[0]];
            }
        }
        return 0;
    }

    private static boolean pelna() {
        for (int pole : plansza) {
            if (pole == 0) return false;
        }
        return true;
    }

    private static void klawisz(char znak) {
        if (znak >= '0' && znak <= '9') {
            if (nowaLiczba || wpis.equals("0")) wpis = String.valueOf(znak);
            else if (wpis.length() < 10) wpis += znak;
            nowaLiczba = false;
            return;
        }
        if (znak == 'C') {
            wpis = "0";
            dzialanie = ' ';
            nowaLiczba = true;
            return;
        }
        double teraz;
        try {
            teraz = Double.parseDouble(wpis);
        } catch (NumberFormatException e) {
            teraz = 0;
        }
        if (dzialanie != ' ' && !nowaLiczba) {
            teraz = switch (dzialanie) {
                case '+' -> pamiec + teraz;
                case '-' -> pamiec - teraz;
                case '*' -> pamiec * teraz;
                default -> pamiec / teraz;
            };
            if (Double.isInfinite(teraz) || Double.isNaN(teraz)) {
                wpis = "Błąd";
                dzialanie = ' ';
                nowaLiczba = true;
                return;
            }
            wpis = teraz == Math.rint(teraz) && Math.abs(teraz) < 1e12
                    ? String.valueOf((long) teraz) : String.valueOf((float) teraz);
        }
        pamiec = teraz;
        dzialanie = znak == '=' ? ' ' : znak;
        nowaLiczba = true;
    }

    private static void refleks() {
        long teraz = Util.getMeasuringTimeMs();
        if (!czeka) {
            czeka = true;
            zielonyOd = teraz + 1500 + LOS.nextInt(3000);
            wynikRefleksu = "Czekaj na zielony";
        } else {
            czeka = false;
            wynikRefleksu = teraz < zielonyOd ? "§cZa wcześnie!" : "§a" + (teraz - zielonyOd) + " ms";
        }
    }

    private static void sprawdz() {
        if (typ == sekret) {
            podpowiedz = "§aBrawo! Nowa liczba";
            sekret = 1 + LOS.nextInt(10);
            Fireworks.play();
        } else {
            podpowiedz = typ < sekret ? "§cZa mało" : "§cZa dużo";
        }
    }

    private static String pad(long n) {
        return n < 10 ? "0" + n : String.valueOf(n);
    }

    private static void ikona(List<Hologram.Kafelek> l, int miejsce, Apka apka) {
        przycisk(l, (miejsce % 3 - 1) * 0.6, 0.3 - miejsce / 3 * 0.29, 56, apka.nazwa(), apka.kolor(),
                () -> ekran = apka.ekran());
    }

    // kafelek bez akcji to zwykly napis
    private static void napis(List<Hologram.Kafelek> l, double v, String tekst) {
        l.add(new Hologram.Kafelek(0, v, 180, tekst, 0, null));
    }

    private static void przycisk(List<Hologram.Kafelek> l, double u, double v, int w, String nazwa, int kolor,
                                 Runnable akcja) {
        l.add(new Hologram.Kafelek(u, v, w, nazwa, kolor, akcja));
    }

    private static void szeroki(List<Hologram.Kafelek> l, double v, String nazwa, int kolor, Runnable akcja) {
        przycisk(l, 0, v, 170, nazwa, kolor, akcja);
    }
}
