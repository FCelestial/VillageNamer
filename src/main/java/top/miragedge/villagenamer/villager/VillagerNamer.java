package top.miragedge.villagenamer.villager;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Villager;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import top.miragedge.villagenamer.VillageNamerPlugin;
import top.miragedge.villagenamer.namegen.NameGenerator;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class VillagerNamer {
    private final VillageNamerPlugin plugin;
    private final NamespacedKey nameKey;

    // Pending names to apply: UUID -> generated name
    // Generated async, applied on main thread in batches
    private final ConcurrentHashMap<UUID, String> pendingNames = new ConcurrentHashMap<>();

    public VillagerNamer(VillageNamerPlugin plugin) {
        this.plugin = plugin;
        this.nameKey = new NamespacedKey(plugin, "villager_name");
    }

    /**
     * Assign a random name to a villager (main thread only).
     */
    public void nameVillager(Villager villager) {
        if (!plugin.getConfigManager().isVillagerNamingEnabled()) return;
        if (hasCustomName(villager)) return;
        if (villager.getCustomName() != null && !villager.getCustomName().isEmpty()) return;

        String format = plugin.getConfigManager().getNameFormat();
        String fullName = NameGenerator.generateVillagerName(format);
        applyName(villager, fullName);
    }

    /**
     * Assign a specific name to a villager (main thread only).
     */
    public void nameVillager(Villager villager, String fullName) {
        if (!plugin.getConfigManager().isVillagerNamingEnabled()) return;
        applyName(villager, fullName);
    }

    /**
     * Queue a villager for async naming.
     * Name is generated off-thread, applied on next main-thread tick in batches.
     * Use this for bulk operations (chunk load, fallback scan).
     */
    public void queueNameAsync(UUID uuid) {
        if (!plugin.getConfigManager().isVillagerNamingEnabled()) return;
        if (pendingNames.containsKey(uuid)) return;

        // 在主线程快照配置，避免异步线程读取 FileConfiguration（可见性/竞态隐患）
        final String format = plugin.getConfigManager().getNameFormat();
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            String fullName = NameGenerator.generateVillagerName(format);
            pendingNames.putIfAbsent(uuid, fullName);
        });
    }

    /**
     * Apply pending names in batches on the main thread.
     * Called every tick with a max batch size to prevent lag.
     */
    public void processPendingBatch(int maxPerTick) {
        if (!plugin.getConfigManager().isVillagerNamingEnabled()) {
            pendingNames.clear();
            return;
        }
        if (pendingNames.isEmpty()) return;

        int processed = 0;
        var iterator = pendingNames.entrySet().iterator();

        while (iterator.hasNext() && processed < maxPerTick) {
            var entry = iterator.next();
            UUID uuid = entry.getKey();
            String name = entry.getValue();
            iterator.remove();

            // Find the entity and apply
            for (var world : plugin.getServer().getWorlds()) {
                var entity = world.getEntity(uuid);
                if (entity instanceof Villager villager && !villager.isDead()) {
                    // Double-check no name was set by another source
                    if (!hasCustomName(villager)
                            && (villager.getCustomName() == null || villager.getCustomName().isEmpty())) {
                        applyName(villager, name);
                    }
                    break;
                }
            }
            processed++;
        }
    }

    /**
     * Get count of pending names.
     */
    public int getPendingCount() {
        return pendingNames.size();
    }

    /**
     * Apply the name to the villager entity and store in PDC (main thread only).
     */
    private void applyName(Villager villager, String fullName) {
        villager.setCustomName(fullName);
        villager.setCustomNameVisible(plugin.getConfigManager().isNameAlwaysVisible());
        villager.getPersistentDataContainer().set(nameKey, PersistentDataType.STRING, fullName);
    }

    /**
     * Get the stored name from a villager's PDC.
     */
    public String getNameFromPDC(Villager villager) {
        PersistentDataContainer pdc = villager.getPersistentDataContainer();
        return pdc.get(nameKey, PersistentDataType.STRING);
    }

    /**
     * Check if a villager has a custom name stored.
     */
    public boolean hasCustomName(Villager villager) {
        return villager.getPersistentDataContainer().has(nameKey, PersistentDataType.STRING);
    }
}
