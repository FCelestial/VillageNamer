package top.miragedge.villagenamer.village;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.generator.structure.GeneratedStructure;
import top.miragedge.villagenamer.VillageNamerPlugin;
import top.miragedge.villagenamer.namegen.NameGenerator;
import top.miragedge.villagenamer.storage.VillageStorage;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;

public class VillageManager implements Runnable {
    private final VillageNamerPlugin plugin;
    private final VillageDisplay display;
    private final VillageStorage storage;
    private int taskId = -1;

    // Track which village each player is in (key -> player UUID)
    // Thread-safe: accessed from async scan task AND main thread (command handler)
    private final ConcurrentHashMap<UUID, String> playerVillageMap = new ConcurrentHashMap<>();

    public VillageManager(VillageNamerPlugin plugin) {
        this.plugin = plugin;
        this.display = new VillageDisplay(plugin);
        this.storage = plugin.getVillageStorage();
    }

    /**
     * Start the periodic village scan task.
     */
    public void start() {
        int interval = plugin.getConfigManager().getVillageScanInterval();
        taskId = Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, this, 60L, interval).getTaskId();
        plugin.getLogger().info("Village scan started (interval: " + interval + " ticks)");
    }

    /**
     * Stop the periodic scan task.
     */
    public void stop() {
        if (taskId != -1) {
            Bukkit.getScheduler().cancelTask(taskId);
            taskId = -1;
        }
    }

    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            checkPlayer(player);
        }
    }

    /**
     * Check a single player for village proximity.
     * Thread-safe: can be called from async task or main thread.
     */
    public void checkPlayer(Player player) {
        if (!player.isOnline()) return;
        if (!plugin.getPlayerConfig().isVillageDisplayEnabled(player.getUniqueId())) return;

        // Check world blacklist
        if (plugin.getConfigManager().isWorldBlacklisted(player.getWorld().getName())) return;

        World world = player.getWorld();
        int chunkX = player.getLocation().getBlockX() >> 4;
        int chunkZ = player.getLocation().getBlockZ() >> 4;

        // Check if player is in a village structure
        Optional<GeneratedStructure> villageOpt = StructureDetector.findVillageAt(world, chunkX, chunkZ);

        if (villageOpt.isPresent()) {
            GeneratedStructure structure = villageOpt.get();

            // Verify player is actually inside the bounding box
            if (!StructureDetector.isInsideVillage(player, structure)) {
                // Check adjacent chunks
                villageOpt = checkAdjacentChunks(world, chunkX, chunkZ, player);
                if (villageOpt.isEmpty()) {
                    handleExit(player);
                    return;
                }
                structure = villageOpt.get();
            }

            String villageKey = StructureDetector.getVillageKey(world, structure);
            String currentVillage = playerVillageMap.get(player.getUniqueId());

            // If already in this village, skip
            if (villageKey.equals(currentVillage)) {
                return;
            }

            // Get or generate village name
            String villageName = storage.getVillageName(villageKey);
            if (villageName == null) {
                villageName = NameGenerator.generateVillageName();
                storage.setVillageName(villageKey, villageName);
            }

            // Display and track
            final String finalName = villageName;
            playerVillageMap.put(player.getUniqueId(), villageKey);
            Bukkit.getScheduler().runTask(plugin, () -> display.showVillageName(player, finalName));

        } else {
            handleExit(player);
        }
    }

    /**
     * Check adjacent chunks for a village structure that contains the player.
     */
    private Optional<GeneratedStructure> checkAdjacentChunks(World world, int cx, int cz, Player player) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                Optional<GeneratedStructure> opt = StructureDetector.findVillageAt(world, cx + dx, cz + dz);
                if (opt.isPresent() && StructureDetector.isInsideVillage(player, opt.get())) {
                    return opt;
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Handle player leaving a village.
     */
    private void handleExit(Player player) {
        String previous = playerVillageMap.remove(player.getUniqueId());
        if (previous != null) {
            Bukkit.getScheduler().runTask(plugin, () -> display.clearVillageName(player));
        }
    }

    /**
     * Check if a player is currently tracked as in a village.
     */
    public boolean isInVillage(Player player) {
        return playerVillageMap.containsKey(player.getUniqueId());
    }

    /**
     * Get the village key for the player's current village.
     */
    public String getVillageKey(Player player) {
        return playerVillageMap.get(player.getUniqueId());
    }
}