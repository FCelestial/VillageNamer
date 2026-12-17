package top.miragedge.villagenamer.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import top.miragedge.villagenamer.VillageNamerPlugin;

public class PlayerQuitListener implements Listener {
    private final VillageNamerPlugin plugin;

    public PlayerQuitListener(VillageNamerPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        plugin.getVillageManager().onPlayerQuit(event.getPlayer().getUniqueId());
    }
}
