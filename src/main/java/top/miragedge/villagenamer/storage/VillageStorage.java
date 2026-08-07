package top.miragedge.villagenamer.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import top.miragedge.villagenamer.VillageNamerPlugin;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class VillageStorage {
    private final VillageNamerPlugin plugin;
    private final File file;
    private final Gson gson;
    private final ConcurrentHashMap<String, String> villages;

    public VillageStorage(VillageNamerPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "villages.json");
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.villages = new ConcurrentHashMap<>();
    }

    public void load() {
        if (!file.exists()) {
            plugin.getLogger().info("No villages.json found, starting fresh");
            return;
        }
        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            Type type = new TypeToken<Map<String, String>>(){}.getType();
            Map<String, String> loaded = gson.fromJson(reader, type);
            if (loaded != null) {
                villages.clear();
                villages.putAll(loaded);
                plugin.getLogger().info("Loaded " + villages.size() + " villages from storage");
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to load villages.json: " + e.getMessage());
        }
    }

    public void save() {
        try {
            if (!file.getParentFile().exists()) file.getParentFile().mkdirs();
            try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
                gson.toJson(villages, writer);
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to save villages.json: " + e.getMessage());
        }
    }

    public String getVillageName(String key) {
        return villages.get(key);
    }

    public void setVillageName(String key, String name) {
        villages.put(key, name);
    }

    public boolean hasVillage(String key) {
        return villages.containsKey(key);
    }

    public int size() {
        return villages.size();
    }

    public Map<String, String> getAll() {
        return new ConcurrentHashMap<>(villages);
    }
}