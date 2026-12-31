package pl.mojmod.deathscreen;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Ustawienia z hologramu, zapisywane w config/deathscreen.properties */
public final class Config {
    public static boolean deathScreen = true;
    public static boolean appleAnimation = true;
    public static boolean bossAlerts = true;
    public static boolean hudFps, hudCoords, hudClock, hudCps;
    public static int deathStyle = 0;
    public static int cosmetic = 0;
    public static int theme = 0;
    public static int crosshair = 0;
    public static int killMode = 2; // 0 = wylaczone, 1 = tylko gracze, 2 = wszystko

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("deathscreen.properties");
    }

    public static void load() {
        if (!Files.exists(path())) return;
        try (Reader reader = Files.newBufferedReader(path())) {
            Properties p = new Properties();
            p.load(reader);
            deathScreen = flag(p, "deathScreen", true);
            appleAnimation = flag(p, "appleAnimation", true);
            bossAlerts = flag(p, "bossAlerts", true);
            hudFps = flag(p, "hudFps", false);
            hudCoords = flag(p, "hudCoords", false);
            hudClock = flag(p, "hudClock", false);
            hudCps = flag(p, "hudCps", false);
            deathStyle = number(p, "deathStyle", 0, DeathStyle.WSZYSTKIE.length);
            cosmetic = number(p, "cosmetic", 0, Cosmetics.NAZWY.length);
            theme = number(p, "theme", 0, Theme.WSZYSTKIE.length);
            crosshair = number(p, "crosshair", 0, Extras.CELOWNIKI.length);
            killMode = number(p, "killMode", 2, 3);
        } catch (IOException e) {
            System.err.println("[deathscreen] Nie udalo sie wczytac ustawien: " + e);
        }
    }

    private static boolean flag(Properties p, String key, boolean def) {
        return Boolean.parseBoolean(p.getProperty(key, String.valueOf(def)));
    }

    private static int number(Properties p, String key, int def, int limit) {
        try {
            return Math.floorMod(Integer.parseInt(p.getProperty(key, String.valueOf(def))), limit);
        } catch (NumberFormatException e) {
            return def;
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("deathScreen", String.valueOf(deathScreen));
        p.setProperty("appleAnimation", String.valueOf(appleAnimation));
        p.setProperty("bossAlerts", String.valueOf(bossAlerts));
        p.setProperty("hudFps", String.valueOf(hudFps));
        p.setProperty("hudCoords", String.valueOf(hudCoords));
        p.setProperty("hudClock", String.valueOf(hudClock));
        p.setProperty("hudCps", String.valueOf(hudCps));
        p.setProperty("deathStyle", String.valueOf(deathStyle));
        p.setProperty("cosmetic", String.valueOf(cosmetic));
        p.setProperty("theme", String.valueOf(theme));
        p.setProperty("crosshair", String.valueOf(crosshair));
        p.setProperty("killMode", String.valueOf(killMode));
        try (Writer writer = Files.newBufferedWriter(path())) {
            p.store(writer, "VoidEngine");
        } catch (IOException e) {
            System.err.println("[deathscreen] Nie udalo sie zapisac ustawien: " + e);
        }
    }
}
