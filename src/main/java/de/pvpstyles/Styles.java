package de.pvpstyles;

import net.fabricmc.loader.api.FabricLoader;
import java.io.File;
import java.nio.file.*;
import java.util.*;

public final class Styles {
    public static final Style VANILLA = new Style("vanilla", "Vanilla", 0x8A8A9A, 0, 1, 1, false, false, null);
    private static final List<Style> BUILTIN = new ArrayList<>();
    private static void t(String name, int tint, float amt, float bri) {
        BUILTIN.add(new Style(name.toLowerCase().replace(' ', '_'), name, tint, amt, bri, 1.2f, false, false, null));
    }
    static {
        BUILTIN.add(VANILLA);
        t("Gold", 0xFFC400, 1f, 1.15f);      t("Violet", 0xA855F7, 1f, 1.2f);
        t("Eis", 0x5CCBFF, 1f, 1.2f);        t("Blut", 0xE11D2E, 1f, 1.1f);
        t("Neon Grün", 0x39FF14, 1f, 1.3f);  t("Cyan", 0x00F0FF, 1f, 1.25f);
        t("Pink", 0xFF4FA3, 1f, 1.2f);       t("Sunset", 0xFF6A3D, 1f, 1.2f);
        t("Toxic", 0xB6FF00, 1f, 1.25f);     t("Royal", 0x2F5BFF, 1f, 1.3f);
        t("Mint", 0x6BFFB8, 1f, 1.2f);       t("Void", 0x4B1B8C, 1f, 0.9f);
        t("Lava", 0xFF3B00, 1f, 1.3f);       t("Ozean", 0x0A74DA, 1f, 1.1f);
        t("Candy", 0xFF9CF2, 0.8f, 1.35f);   t("Sand", 0xE8D08A, 0.9f, 1.2f);
        BUILTIN.add(new Style("ashen", "Ashen", 0x777777, 0, 0.85f, 0, false, true, null));
        BUILTIN.add(new Style("milky_way", "Milky Way", 0xFFFFFF, 0, 1.4f, 0, false, true, null));
        BUILTIN.add(new Style("invert", "Invertiert", 0xFFFFFF, 0, 1f, 1f, true, false, null));
    }

    public static Style byId(String id) {
        if (id == null) return VANILLA;
        for (Style s : all()) if (s.id.equals(id)) return s;
        return VANILLA;
    }

    /** Eigene Packs: .minecraft/config/pvpstyles/own/<Name>/assets/minecraft/textures/... */
    public static List<Style> own() {
        List<Style> r = new ArrayList<>();
        Path dir = FabricLoader.getInstance().getConfigDir().resolve("pvpstyles/own");
        File[] kids = dir.toFile().listFiles(File::isDirectory);
        if (kids == null) { dir.toFile().mkdirs(); return r; }
        for (File k : kids) r.add(new Style("own:" + k.getName(), k.getName(), 0x55FFAA, 0, 1, 1, false, false, k.toPath()));
        return r;
    }
    public static List<Style> all() { List<Style> l = new ArrayList<>(BUILTIN); l.addAll(own()); return l; }

    /** Alle Styles, die fuer dieses Target sinnvoll sind (Own nur, wenn Texturen dafuer existieren). */
    public static List<Style> forTarget(Target t) {
        List<Style> r = new ArrayList<>(BUILTIN);
        for (Style o : own()) for (String tex : t.textures())
            if (Files.exists(o.ownRoot.resolve("assets/minecraft/textures/" + tex + ".png"))) { r.add(o); break; }
        return r;
    }
}
