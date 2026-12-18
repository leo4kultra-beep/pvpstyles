package de.pvpstyles;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.util.*;

/** Speichert, welcher Style pro Target gerade aktiv ist. */
public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pvpstyles.json");
    public static Map<String, String> applied = new HashMap<>();

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Map<String, String> m = GSON.fromJson(Files.readString(FILE), new TypeToken<Map<String, String>>() {}.getType());
                if (m != null) applied = m;
            }
        } catch (Exception ignored) {}
    }
    public static void save() {
        try { Files.writeString(FILE, GSON.toJson(applied)); } catch (Exception ignored) {}
    }
}
