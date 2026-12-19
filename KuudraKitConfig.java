package dev.kuudrakit;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;

/** Per-feature on/off switches stored in config/kuudrakit.json. A missing key means off. */
public final class KuudraKitConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private Map<String, Boolean> features = new LinkedHashMap<>();

    private static KuudraKitConfig current = new KuudraKitConfig();

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("kuudrakit.json");
    }

    public static boolean isEnabled(String feature) {
        return Boolean.TRUE.equals(current.features.get(feature));
    }

    public static void setEnabled(String feature, boolean value) {
        current.features.put(feature, value);
        save();
    }

    public static void load() {
        Path file = path();
        if (!Files.exists(file)) {
            save();
            return;
        }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            KuudraKitConfig loaded = GSON.fromJson(reader, KuudraKitConfig.class);
            if (loaded != null && loaded.features != null) {
                current = loaded;
            }
        } catch (IOException | RuntimeException e) {
            KuudraKit.LOGGER.warn("config unreadable, using defaults: {}", e.toString());
        }
    }

    public static void save() {
        Path file = path();
        Path temp = file.resolveSibling("kuudrakit.json.tmp");
        try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
            GSON.toJson(current, writer);
        } catch (IOException e) {
            KuudraKit.LOGGER.warn("config save failed: {}", e.toString());
            return;
        }
        try {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            KuudraKit.LOGGER.warn("config save failed: {}", e.toString());
        }
    }
}
