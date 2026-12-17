package top.miragedge.villagenamer.listener;

import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkLoadEvent;
import top.miragedge.villagenamer.VillageNamerPlugin;

public class ChunkLoadListener implements Listener {
    private final VillageNamerPlugin plugin;

    public ChunkLoadListener(VillageNamerPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChunkLoad(ChunkLoadEvent event) {
        // Collect villagers that need naming, queue them for async processing
        for (var entity : event.getChunk().getEntities()) {
            if (entity instanceof Villager villager && !villager.isDead()) {
                if (!plugin.getVillagerNamer().hasCustomName(villager)) {
                    plugin.getVillagerNamer().queueNameAsync(villager.getUniqueId());
                }
            }
        }
    }
}