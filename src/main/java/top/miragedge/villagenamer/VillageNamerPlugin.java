package top.miragedge.villagenamer;

import org.bukkit.World;
import org.bukkit.entity.Villager;
import org.bukkit.plugin.java.JavaPlugin;
import top.miragedge.villagenamer.config.ConfigManager;
import top.miragedge.villagenamer.village.VillageManager;
import top.miragedge.villagenamer.village.StructureDetector;
import top.miragedge.villagenamer.villager.VillagerNamer;
import top.miragedge.villagenamer.storage.VillageStorage;
import top.miragedge.villagenamer.storage.PlayerConfig;
import top.miragedge.villagenamer.command.VillageCommand;
import top.miragedge.villagenamer.listener.EntitySpawnListener;
import top.miragedge.villagenamer.listener.PlayerMoveListener;
import top.miragedge.villagenamer.listener.BellListener;
import top.miragedge.villagenamer.listener.ChunkLoadListener;
import top.miragedge.villagenamer.listener.VillagerDeathListener;

public class VillageNamerPlugin extends JavaPlugin {
    private static VillageNamerPlugin instance;
    private ConfigManager configManager;
    private VillageManager villageManager;
    private VillagerNamer villagerNamer;
    private VillageStorage villageStorage;
    private PlayerConfig playerConfig;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        this.configManager = new ConfigManager(this);
        this.villageStorage = new VillageStorage(this);
        this.playerConfig = new PlayerConfig(this);
        this.villageManager = new VillageManager(this);
        this.villagerNamer = new VillagerNamer(this);

        // Initialize structure detection (supports custom datapack structures)
        StructureDetector.init();

        villageStorage.load();
        playerConfig.load();

        VillageCommand command = new VillageCommand(this);
        getCommand("village").setExecutor(command);
        getCommand("village").setTabCompleter(command);

        getServer().getPluginManager().registerEvents(new EntitySpawnListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerMoveListener(this), this);
        getServer().getPluginManager().registerEvents(new BellListener(this), this);
        getServer().getPluginManager().registerEvents(new ChunkLoadListener(this), this);
        getServer().getPluginManager().registerEvents(new VillagerDeathListener(this), this);

        villageManager.start();

        // Name existing villagers in loaded chunks (delayed to ensure server is ready)
        getServer().getScheduler().runTaskLater(this, () -> {
            int count = 0;
            for (World world : getServer().getWorlds()) {
                for (var entity : world.getEntitiesByClass(Villager.class)) {
                    if (!entity.isDead()) {
                        villagerNamer.nameVillager(entity);
                        count++;
                    }
                }
            }
            getLogger().info("已命名 " + count + " 个现有村民");
        }, 100L); // 5 seconds after enable
        getLogger().info("VillageNamer v" + getDescription().getVersion() + " 已启用 - 村庄命名 + 村民命名");
        getLogger().info("已检测到 " + StructureDetector.getAllVillageTypes().length + " 种村庄结构类型");
    }

    @Override
    public void onDisable() {
        if (villageManager != null) villageManager.stop();
        if (villageStorage != null) villageStorage.save();
        if (playerConfig != null) playerConfig.save();
        getLogger().info("VillageNamer 已禁用");
    }

    public static VillageNamerPlugin getInstance() { return instance; }
    public ConfigManager getConfigManager() { return configManager; }
    public VillageManager getVillageManager() { return villageManager; }
    public VillagerNamer getVillagerNamer() { return villagerNamer; }
    public VillageStorage getVillageStorage() { return villageStorage; }
    public PlayerConfig getPlayerConfig() { return playerConfig; }
}