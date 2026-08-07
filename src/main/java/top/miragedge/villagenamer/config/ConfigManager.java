package top.miragedge.villagenamer.config;

import top.miragedge.villagenamer.VillageNamerPlugin;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;

public class ConfigManager {
    private final VillageNamerPlugin plugin;
    private FileConfiguration config;

    public ConfigManager(VillageNamerPlugin plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
    }

    public void reload() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();
    }

    // === Village detection ===
    public int getVillageScanInterval() {
        return Math.max(10, config.getInt("village.scan-interval", 40));
    }

    public int getVillageDisplayDuration() {
        return Math.max(20, config.getInt("village.display-duration", 80));
    }

    public int getVillageExitRange() {
        return Math.max(10, config.getInt("village.exit-range", 60));
    }

    // === Villager naming ===
    public boolean isVillagerNamingEnabled() {
        return config.getBoolean("villager.enabled", true);
    }

    public boolean isNameAlwaysVisible() {
        return config.getBoolean("villager.name-always-visible", false);
    }

    public boolean isInheritLastName() {
        return config.getBoolean("villager.inherit-last-name", true);
    }

    public String getNameFormat() {
        return config.getString("villager.name-format", "{last}{first}");
    }

    // === Player defaults ===
    public boolean isShowVillageNameByDefault() {
        return config.getBoolean("player.show-village-name", true);
    }

    public boolean isShowVillagerNameByDefault() {
        return config.getBoolean("player.show-villager-name", true);
    }

    // === World blacklist ===
    public boolean isWorldBlacklisted(String worldName) {
        List<String> blacklist = config.getStringList("world-blacklist");
        return blacklist.contains(worldName);
    }

    // === Villager death broadcast ===
    public boolean isVillagerDeathBroadcastEnabled() {
        return config.getInt("villager.death-broadcast-range", 128) > 0;
    }

    public int getVillagerDeathBroadcastRange() {
        return config.getInt("villager.death-broadcast-range", 128);
    }
}