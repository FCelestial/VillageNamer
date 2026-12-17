package top.miragedge.villagenamer.config;

import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import top.miragedge.villagenamer.VillageNamerPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ConfigManager {
    private final VillageNamerPlugin plugin;
    private volatile FileConfiguration config;
    private volatile List<NoDisplayZone> noDisplayZones = List.of();

    public ConfigManager(VillageNamerPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();
        this.noDisplayZones = parseNoDisplayZones();
    }

    // === Debug logging ===
    public boolean isDebugLoggingEnabled() {
        return config.getBoolean("debug.logging", false);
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

    // === No-display zones ===
    /** 判断某世界坐标是否处于「不显示村庄提示」的屏蔽区域内。 */
    public boolean isInNoDisplayZone(World world, double x, double z) {
        for (NoDisplayZone zone : noDisplayZones) {
            if (zone.contains(world, x, z)) return true;
        }
        return false;
    }

    public List<NoDisplayZone> getNoDisplayZones() {
        return noDisplayZones;
    }

    private List<NoDisplayZone> parseNoDisplayZones() {
        List<NoDisplayZone> zones = new ArrayList<>();
        for (Map<?, ?> raw : config.getMapList("village.no-display-zones")) {
            NoDisplayZone zone = NoDisplayZone.parse(raw);
            if (zone != null) zones.add(zone);
        }
        return zones;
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