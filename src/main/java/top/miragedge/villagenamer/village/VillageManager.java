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

/**
 * 周期性扫描玩家所在村庄并显示名称。
 * <p>
 * 注意：本任务的调度必须使用主线程（{@code runTaskTimer}），因为
 * {@link StructureDetector#findVillageAt} 内部调用 {@link World#getStructures} 等
 * Bukkit World API，只能在主线程调用（异步线程调用会抛异常/产生数据竞争）。
 */
public class VillageManager implements Runnable {
    private final VillageNamerPlugin plugin;
    private final VillageDisplay display;
    private final VillageStorage storage;
    private int taskId = -1;

    /** 玩家当前跟踪的村庄：UUID -> 村庄信息（仅主线程访问） */
    private final ConcurrentHashMap<UUID, TrackedVillage> playerVillageMap = new ConcurrentHashMap<>();

    /** 玩家所在村庄的跟踪信息（key + 结构中心坐标，用于 exit-range 边界缓冲） */
    private static final class TrackedVillage {
        final String key;
        final UUID worldId;
        final int centerX;
        final int centerZ;

        TrackedVillage(String key, UUID worldId, int centerX, int centerZ) {
            this.key = key;
            this.worldId = worldId;
            this.centerX = centerX;
            this.centerZ = centerZ;
        }
    }

    public VillageManager(VillageNamerPlugin plugin) {
        this.plugin = plugin;
        this.display = new VillageDisplay(plugin);
        this.storage = plugin.getVillageStorage();
    }

    /**
     * Start the periodic village scan task (main thread).
     */
    public void start() {
        int interval = plugin.getConfigManager().getVillageScanInterval();
        taskId = Bukkit.getScheduler().runTaskTimer(plugin, this, 60L, interval).getTaskId();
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
     * Check a single player for village proximity. 必须主线程调用。
     */
    public void checkPlayer(Player player) {
        if (!player.isOnline()) return;
        UUID uid = player.getUniqueId();

        // 玩家关闭显示：清除跟踪
        if (!plugin.getPlayerConfig().isVillageDisplayEnabled(uid)) {
            handleExit(player, true);
            return;
        }

        // 世界黑名单：不检测，并强制清除跟踪（避免跨世界残留）
        if (plugin.getConfigManager().isWorldBlacklisted(player.getWorld().getName())) {
            handleExit(player, true);
            return;
        }

        // 主城等屏蔽区域内不显示村庄提示
        if (plugin.getConfigManager().isInNoDisplayZone(
                player.getWorld(),
                player.getLocation().getX(),
                player.getLocation().getZ())) {
            handleExit(player, true);
            return;
        }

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
                    handleExit(player, false);
                    return;
                }
                structure = villageOpt.get();
            }

            String villageKey = StructureDetector.getVillageKey(world, structure);
            TrackedVillage current = playerVillageMap.get(uid);
            // If already in this village, skip
            if (current != null && current.key.equals(villageKey)) {
                return;
            }

            // Get or generate village name
            String villageName = storage.getVillageName(villageKey);
            if (villageName == null) {
                villageName = NameGenerator.generateVillageName();
                storage.setVillageName(villageKey, villageName);
            }

            // Display and track
            var bb = structure.getBoundingBox();
            playerVillageMap.put(uid, new TrackedVillage(
                    villageKey, world.getUID(), (int) bb.getCenterX(), (int) bb.getCenterZ()));
            display.showVillageName(player, villageName);
        } else {
            handleExit(player, false);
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
     * 处理玩家离开村庄。
     *
     * @param force true 时无条件清除（屏蔽区域/黑名单/关闭显示）；
     *              false 时按 exit-range 留出边界缓冲，避免在村庄边缘来回抖动导致标题闪烁
     */
    private void handleExit(Player player, boolean force) {
        TrackedVillage prev = playerVillageMap.remove(player.getUniqueId());
        if (prev == null) return;

        if (!force && prev.worldId.equals(player.getWorld().getUID())) {
            int exitRange = plugin.getConfigManager().getVillageExitRange();
            double dx = player.getLocation().getX() - prev.centerX;
            double dz = player.getLocation().getZ() - prev.centerZ;
            if (exitRange > 0 && dx * dx + dz * dz <= (double) exitRange * exitRange) {
                // 仍在离开缓冲范围内：恢复跟踪，暂不清除显示
                playerVillageMap.put(player.getUniqueId(), prev);
                return;
            }
        }
        display.clearVillageName(player);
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
        TrackedVillage tracked = playerVillageMap.get(player.getUniqueId());
        return tracked == null ? null : tracked.key;
    }

    /**
     * 玩家退出时清理由本管理器持有的状态。
     */
    public void onPlayerQuit(UUID playerId) {
        playerVillageMap.remove(playerId);
    }
}
