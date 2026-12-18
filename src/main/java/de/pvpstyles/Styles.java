package de.pvpstyles;

import net.fabricmc.loader.api.FabricLoader;
import java.io.File;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;

public final class Styles {
    public static final Style VANILLA = new Style("vanilla", "Vanilla", 0x8A8A9A, 0, 1, 1, false, false, null);
    private static final List<Style> BUILTIN = new ArrayList<>();
    private static void t(String name, int tint, float amt, float bri) {
        BUILTIN.add(new Style(name.toLowerCase().replace(' ', '_'), name, tint, amt, bri, 1.2f, false, false, null));
    }
    static { BUILTIN.add(VANILLA); }

    public static Style byId(String id) {
        if (id == null) return VANILLA;
        for (Style s : all()) if (s.id.equals(id)) return s;
        return VANILLA;
    }

    /** Eigene Packs und installierte Minecraft-Resource-Packs. */
    public static List<Style> own() {
        List<Style> r = new ArrayList<>();
        Path configRoot = FabricLoader.getInstance().getConfigDir().resolve("pvpstyles/own");
        Path gameRoot = FabricLoader.getInstance().getGameDir();
        Path resourcepacks = gameRoot.resolve("resourcepacks");
        try { Files.createDirectories(configRoot); Files.createDirectories(resourcepacks); } catch (Exception ignored) {}

        // Manuell abgelegte Packs
        addPackFolders(r, configRoot);
        // Bereits entpackte Packs direkt aus .minecraft/resourcepacks
        addPackFolders(r, resourcepacks);
        // ZIP-Resourcepacks einmalig in den Import-Ordner entpacken
        Path imported = FabricLoader.getInstance().getConfigDir().resolve("pvpstyles/imported");
        try {
            Files.createDirectories(imported);
            try (var files = Files.list(resourcepacks)) {
                files.filter(f -> f.toString().toLowerCase(Locale.ROOT).endsWith(".zip")).forEach(zip -> {
                    String base = zip.getFileName().toString().replaceFirst("(?i)\\\\.zip$", "");
                    Path out = imported.resolve(base);
                    Path marker = out.resolve(".pvpstyles-imported");
                    if (Files.exists(marker)) return;
                    try (ZipFile zf = new ZipFile(zip.toFile())) {
                        var entries = zf.entries();
                        while (entries.hasMoreElements()) {
                            var e = entries.nextElement();
                            Path dest = out.resolve(e.getName()).normalize();
                            if (!dest.startsWith(out.normalize())) continue;
                            if (e.isDirectory()) Files.createDirectories(dest);
                            else if (e.getName().startsWith("assets/minecraft/textures/")) {
                                Files.createDirectories(dest.getParent());
                                try (var in = zf.getInputStream(e)) { Files.copy(in, dest, StandardCopyOption.REPLACE_EXISTING); }
                            }
                        }
                        Files.createDirectories(out);
                        Files.writeString(marker, "ok");
                    } catch (Exception ex) { ex.printStackTrace(); }
                });
            }
        } catch (Exception ignored) {}
        addPackFolders(r, imported);
        return r;
    }

    private static void addPackFolders(List<Style> result, Path root) {
        File[] kids = root.toFile().listFiles(File::isDirectory);
        if (kids == null) return;
        for (File k : kids) {
            if (k.getName().startsWith(".") || k.getName().equals("pvpstyles_active")) continue;
            Path textures = k.toPath().resolve("assets/minecraft/textures");
            if (Files.isDirectory(textures))
                result.add(new Style("own:" + k.getAbsolutePath(), k.getName(), 0xFF55DDB0,
                        0, 1, 1, false, false, k.toPath()));
        }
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
