package top.miragedge.villagenamer.listener;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import top.miragedge.villagenamer.VillageNamerPlugin;
import top.miragedge.villagenamer.village.StructureDetector;
import top.miragedge.villagenamer.storage.VillageStorage;

import java.util.Optional;

public class VillagerDeathListener implements Listener {
    private final VillageNamerPlugin plugin;

    public VillagerDeathListener(VillageNamerPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onVillagerDeath(EntityDeathEvent event) {
        // Only interested in villagers
        if (!(event.getEntity() instanceof Villager villager)) return;
        if (!plugin.getConfigManager().isVillagerDeathBroadcastEnabled()) return;

        // Get the killer (player)
        Player killer = villager.getKiller();
        if (killer == null) return;

        // Get the villager's name from PDC
        String villagerName = plugin.getVillagerNamer().getNameFromPDC(villager);
        if (villagerName == null) return;

        // Try to get the village name from the death location
        String villageName = getVillageNameAt(villager.getLocation());

        // Build the message
        int range = plugin.getConfigManager().getVillagerDeathBroadcastRange();
        Component message = buildMessage(killer.getName(), villagerName, villageName);

        // Broadcast to players within range
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getWorld().equals(villager.getWorld())
                    && player.getLocation().distance(villager.getLocation()) <= range) {
                player.sendMessage(message);
            }
        }
    }

    /**
     * Get the village name at a given location.
     */
    private String getVillageNameAt(Location location) {
        int chunkX = location.getBlockX() >> 4;
        int chunkZ = location.getBlockZ() >> 4;

        var opt = StructureDetector.findVillageAt(location.getWorld(), chunkX, chunkZ);
        if (opt.isEmpty()) {
            // Check adjacent chunks
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) continue;
                    opt = StructureDetector.findVillageAt(location.getWorld(), chunkX + dx, chunkZ + dz);
                    if (opt.isPresent()) break;
                }
                if (opt.isPresent()) break;
            }
        }

        if (opt.isPresent()) {
            String key = StructureDetector.getVillageKey(location.getWorld(), opt.get());
            return plugin.getVillageStorage().getVillageName(key);
        }
        return null;
    }

    /**
     * Build the death broadcast message.
     */
    private Component buildMessage(String killerName, String villagerName, String villageName) {
        Component msg = Component.text(killerName).color(NamedTextColor.RED)
                .append(Component.text(" 杀死了 ").color(NamedTextColor.GRAY));

        if (villageName != null) {
            msg = msg.append(Component.text(villageName).color(NamedTextColor.GOLD))
                    .append(Component.text("村民 ").color(NamedTextColor.GRAY));
        } else {
            msg = msg.append(Component.text("村民 ").color(NamedTextColor.GRAY));
        }

        msg = msg.append(Component.text(villagerName).color(NamedTextColor.WHITE));
        return msg;
    }
}