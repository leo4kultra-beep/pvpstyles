package de.pvpstyles;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.ResourcePackManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;

/** Baut aus der Auswahl ein Resource Pack (Ordner "pvpstyles_active"), aktiviert es und laedt Texturen neu. */
public final class PackWriter {
    static final String PACK = "pvpstyles_active";
    private static final Map<String, BufferedImage> CACHE = new HashMap<>();

    /** Originale Vanilla-Textur (unabhaengig von anderen Packs). */
    static BufferedImage vanilla(String tex) {
        if (CACHE.containsKey(tex)) return CACHE.get(tex);
        BufferedImage img = null;
        try {
            var sup = MinecraftClient.getInstance().getDefaultResourcePack()
                    .open(ResourceType.CLIENT_RESOURCES, Identifier.of("minecraft", "textures/" + tex + ".png"));
            if (sup != null) try (InputStream in = sup.get()) { img = ImageIO.read(in); }
        } catch (Exception ignored) {}
        CACHE.put(tex, img);
        return img;
    }

    public static void apply(Map<String, String> sel) {
        Config.applied = new HashMap<>(sel);
        Config.save();
        try {
            Path dir = FabricLoader.getInstance().getGameDir().resolve("resourcepacks").resolve(PACK);
            if (Files.exists(dir)) try (var w = Files.walk(dir)) {
                w.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            }
            Files.createDirectories(dir);
            Files.writeString(dir.resolve("pack.mcmeta"),
                    "{\"pack\":{\"pack_format\":75,\"description\":\"PvP Styles (automatisch erzeugt)\"}}");
            for (Target t : Targets.ALL) {
                Style s = Styles.byId(sel.get(t.id()));
                if (s.isVanilla()) continue;
                for (String tex : t.textures()) {
                    BufferedImage img = s.render(tex);
                    if (img == null) continue;
                    Path out = dir.resolve("assets/minecraft/textures/" + tex + ".png");
                    Files.createDirectories(out.getParent());
                    ImageIO.write(img, "png", out.toFile());
                }
            }
        } catch (Exception e) { e.printStackTrace(); return; }
        enableAndReload();
    }

    private static void enableAndReload() {
        MinecraftClient mc = MinecraftClient.getInstance();
        ResourcePackManager mgr = mc.getResourcePackManager();
        mgr.scanPacks();
        String id = "file/" + PACK;
        List<String> ids = new ArrayList<>(mgr.getEnabledIds());
        boolean was = ids.remove(id);
        ids.add(id); // ganz oben, damit es alles andere ueberschreibt
        mgr.setEnabledProfiles(ids);
        mc.options.refreshResourcePacks(mgr);
        if (was) mc.reloadResources();
    }
}
