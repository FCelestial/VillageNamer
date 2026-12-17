package top.miragedge.villagenamer.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import top.miragedge.villagenamer.VillageNamerPlugin;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerConfig {
    private final VillageNamerPlugin plugin;
    private final File file;
    private final Gson gson;
    private final ConcurrentHashMap<UUID, PlayerSettings> playerSettings;

    private static class PlayerSettings {
        boolean showVillageName;
        boolean showVillagerName;

        PlayerSettings(boolean showVillageName, boolean showVillagerName) {
            this.showVillageName = showVillageName;
            this.showVillagerName = showVillagerName;
        }
    }

    public PlayerConfig(VillageNamerPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "playerdata.json");
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.playerSettings = new ConcurrentHashMap<>();
    }

    public void load() {
        if (!file.exists()) return;
        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            Type type = new TypeToken<Map<String, PlayerSettings>>(){}.getType();
            Map<String, PlayerSettings> loaded = gson.fromJson(reader, type);
            if (loaded != null) {
                java.util.Map<UUID, PlayerSettings> parsed = new java.util.HashMap<>();
                for (java.util.Map.Entry<String, PlayerSettings> e : loaded.entrySet()) {
                    try {
                        parsed.put(UUID.fromString(e.getKey()), e.getValue());
                    } catch (IllegalArgumentException ex) {
                        plugin.getLogger().warning("playerdata.json 含非法 UUID，已跳过: " + e.getKey());
                    }
                }
                playerSettings.clear();
                playerSettings.putAll(parsed);
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to load playerdata.json: " + e.getMessage());
        }
    }

    public void save() {
        try {
            if (!file.getParentFile().exists()) file.getParentFile().mkdirs();
            try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
                Map<String, PlayerSettings> toSave = new ConcurrentHashMap<>();
                playerSettings.forEach((uuid, settings) -> toSave.put(uuid.toString(), settings));
                gson.toJson(toSave, writer);
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to save playerdata.json: " + e.getMessage());
        }
    }

    private PlayerSettings getOrCreate(UUID uuid) {
        return playerSettings.computeIfAbsent(uuid, k ->
                new PlayerSettings(
                        plugin.getConfigManager().isShowVillageNameByDefault(),
                        plugin.getConfigManager().isShowVillagerNameByDefault()
                ));
    }

    public boolean isVillageDisplayEnabled(UUID uuid) {
        return getOrCreate(uuid).showVillageName;
    }

    public void setVillageDisplayEnabled(UUID uuid, boolean enabled) {
        getOrCreate(uuid).showVillageName = enabled;
    }

    public boolean isVillagerNameVisible(UUID uuid) {
        return getOrCreate(uuid).showVillagerName;
    }

    public void setVillagerNameVisible(UUID uuid, boolean visible) {
        getOrCreate(uuid).showVillagerName = visible;
    }
}