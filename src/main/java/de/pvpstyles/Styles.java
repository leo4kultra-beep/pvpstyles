package de.pvpstyles;

import net.fabricmc.loader.api.FabricLoader;
import java.io.File;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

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
        Path configDir = FabricLoader.getInstance().getConfigDir().resolve("pvpstyles/own");
        Path gamePacks = FabricLoader.getInstance().getGameDir().resolve("resourcepacks");
        Path imported = FabricLoader.getInstance().getConfigDir().resolve("pvpstyles/imported");
        try {
            Files.createDirectories(configDir);
            Files.createDirectories(gamePacks);
            Files.createDirectories(imported);
            // Make installed ZIP resource packs available as selectable per-item styles.
            try (var files = Files.list(gamePacks)) {
                for (Path pack : files.filter(p -> p.toString().toLowerCase(Locale.ROOT).endsWith(".zip")).toList()) {
                    Path out = imported.resolve(pack.getFileName().toString().replaceAll("(?i)\\.zip$", ""));
                    if (!Files.isDirectory(out)) extractPack(pack, out);
                }
            }
        } catch (Exception ignored) {}
        Set<Path> roots = new LinkedHashSet<>();
        roots.add(configDir);
        roots.add(gamePacks);
        roots.add(imported);
        for (Path root : roots) {
            File[] kids = root.toFile().listFiles(File::isDirectory);
            if (kids == null) continue;
            for (File k : kids) {
                Path textureRoot = k.toPath();
                // Resource packs can either contain assets/ directly or a single wrapper folder.
                if (!Files.isDirectory(textureRoot.resolve("assets/minecraft/textures"))) {
                    File[] nested = textureRoot.toFile().listFiles(File::isDirectory);
                    if (nested != null) for (File n : nested) {
                        if (Files.isDirectory(n.toPath().resolve("assets/minecraft/textures"))) { textureRoot = n.toPath(); break; }
                    }
                }
                if (Files.isDirectory(textureRoot.resolve("assets/minecraft/textures"))) {
                    final Path packRoot = textureRoot;
                    String id = "own:" + root.getFileName() + ":" + k.getName();
                    boolean duplicate = r.stream().anyMatch(x -> x.ownRoot.equals(packRoot));
                    if (!duplicate) r.add(new Style(id, k.getName(), 0x55FFAA, 0, 1, 1, false, false, packRoot));
                }
            }
        }
        return r;
    }

    private static void extractPack(Path zip, Path destination) {
        try (ZipInputStream in = new ZipInputStream(Files.newInputStream(zip))) {
            ZipEntry entry;
            while ((entry = in.getNextEntry()) != null) {
                Path out = destination.resolve(entry.getName()).normalize();
                if (!out.startsWith(destination.normalize())) continue;
                if (entry.isDirectory()) Files.createDirectories(out);
                else {
                    Files.createDirectories(out.getParent());
                    Files.copy(in, out, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (Exception ignored) {}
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
