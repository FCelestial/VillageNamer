package top.miragedge.villagenamer.listener;

import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import top.miragedge.villagenamer.VillageNamerPlugin;
import top.miragedge.villagenamer.villager.NameInheritance;

public class EntitySpawnListener implements Listener {
    private final VillageNamerPlugin plugin;
    private final NameInheritance inheritance;

    public EntitySpawnListener(VillageNamerPlugin plugin) {
        this.plugin = plugin;
        this.inheritance = new NameInheritance(plugin);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onVillagerSpawn(CreatureSpawnEvent event) {
        handleVillagerSpawn(event.getEntity());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntitySpawn(EntitySpawnEvent event) {
        handleVillagerSpawn(event.getEntity());
    }

    private void handleVillagerSpawn(org.bukkit.entity.Entity entity) {
        if (!(entity instanceof Villager villager)) return;
        if (!plugin.getConfigManager().isVillagerNamingEnabled()) return;

        // Schedule naming on next tick to ensure entity is fully initialized
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (!villager.isValid()) return;

            if (!villager.isAdult()) {
                // Baby villager: inherit name
                inheritance.inheritName(villager);
            } else {
                // Adult villager: generate random name
                plugin.getVillagerNamer().nameVillager(villager);
            }
        });
    }
}