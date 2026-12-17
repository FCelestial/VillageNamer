package top.miragedge.villagenamer;

import org.bukkit.Bukkit;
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
import top.miragedge.villagenamer.listener.PlayerQuitListener;
import top.miragedge.villagenamer.listener.VillagerDeathListener;

public class VillageNamerPlugin extends JavaPlugin {
    private static VillageNamerPlugin instance;
    private ConfigManager configManager;
    private VillageManager villageManager;
    private VillagerNamer villagerNamer;
    private VillageStorage villageStorage;
    private PlayerConfig playerConfig;

    private int batchTaskId = -1;
    private int fallbackTaskId = -1;
    private int autosaveTaskId = -1;

    // Max villagers to name per tick on main thread (prevents lag with hundreds of villagers)
    private static final int MAX_BATCH_PER_TICK = 10;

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
        getServer().getPluginManager().registerEvents(new PlayerQuitListener(this), this);

        villageManager.start();

        // Batch processor: every tick, apply pending names in small batches
        batchTaskId = Bukkit.getScheduler().runTaskTimer(this, () ->
                villagerNamer.processPendingBatch(MAX_BATCH_PER_TICK), 1L, 1L).getTaskId();

        // Initial scan: collect all unnamed villagers, queue for async naming
        getServer().getScheduler().runTaskLater(this, () -> {
            int count = 0;
            for (World world : getServer().getWorlds()) {
                for (var entity : world.getEntitiesByClass(Villager.class)) {
                    if (!entity.isDead() && !villagerNamer.hasCustomName(entity)) {
                        villagerNamer.queueNameAsync(entity.getUniqueId());
                        count++;
                    }
                }
            }
            if (count > 0) {
                logDebug("发现 " + count + " 个未命名村民，已加入异步命名队列");
            }
        }, 100L); // 5 seconds after enable

        // 定期自动保存（每 5 分钟），避免崩溃/热卸载时丢失新命名与新设置
        autosaveTaskId = Bukkit.getScheduler().runTaskTimer(this, () -> {
            villageStorage.save();
            playerConfig.save();
        }, 6000L, 6000L).getTaskId();

        // Fallback scan: every 5 minutes, collect unnamed villagers
        fallbackTaskId = getServer().getScheduler().runTaskTimer(this, () -> {
            int count = 0;
            for (World world : getServer().getWorlds()) {
                for (var entity : world.getEntitiesByClass(Villager.class)) {
                    if (!entity.isDead() && !villagerNamer.hasCustomName(entity)) {
                        villagerNamer.queueNameAsync(entity.getUniqueId());
                        count++;
                    }
                }
            }
            if (count > 0) {
                logDebug("兜底扫描: 发现 " + count + " 个未命名村民，已加入队列");
            }
        }, 6000L, 6000L).getTaskId(); // First run after 5 min, then every 5 min

        getLogger().info("VillageNamer v" + getDescription().getVersion() + " 已启用 - 村庄命名 + 村民命名");
        getLogger().info("已检测到 " + StructureDetector.getAllVillageTypes().length + " 种村庄结构类型");
        getLogger().info("异步批处理: 每tick最多命名 " + MAX_BATCH_PER_TICK + " 个村民");
    }

    @Override
    public void onDisable() {
        if (villageManager != null) villageManager.stop();
        if (batchTaskId != -1) getServer().getScheduler().cancelTask(batchTaskId);
        if (fallbackTaskId != -1) getServer().getScheduler().cancelTask(fallbackTaskId);
        if (autosaveTaskId != -1) getServer().getScheduler().cancelTask(autosaveTaskId);
        if (villageStorage != null) villageStorage.save();
        if (playerConfig != null) playerConfig.save();
        getLogger().info("VillageNamer 已禁用");
    }

    /**
     * 输出调试日志（仅当配置 debug.logging=true 时可见，默认关闭）。
     */
    public void logDebug(String message) {
        if (configManager.isDebugLoggingEnabled()) {
            getLogger().info("[Debug] " + message);
        }
    }

    public static VillageNamerPlugin getInstance() { return instance; }
    public ConfigManager getConfigManager() { return configManager; }
    public VillageManager getVillageManager() { return villageManager; }
    public VillagerNamer getVillagerNamer() { return villagerNamer; }
    public VillageStorage getVillageStorage() { return villageStorage; }
    public PlayerConfig getPlayerConfig() { return playerConfig; }
}