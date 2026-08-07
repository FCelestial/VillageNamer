package top.miragedge.villagenamer.listener;

import org.bukkit.World;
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
        // Skip if the chunk was loaded for generation (not from disk)
        if (event.isNewChunk()) return;

        // Name villagers in this chunk that haven't been named yet
        for (var entity : event.getChunk().getEntities()) {
            if (entity instanceof Villager villager && !villager.isDead()) {
                plugin.getVillagerNamer().nameVillager(villager);
            }
        }
    }
}