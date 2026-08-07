package top.miragedge.villagenamer.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import top.miragedge.villagenamer.VillageNamerPlugin;

public class PlayerMoveListener implements Listener {
    private final VillageNamerPlugin plugin;

    public PlayerMoveListener(VillageNamerPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        // Only process if village display is enabled for this player
        if (!plugin.getPlayerConfig().isVillageDisplayEnabled(player.getUniqueId())) return;

        // Only trigger on chunk boundary crossing
        int fromX = event.getFrom().getBlockX() >> 4;
        int fromZ = event.getFrom().getBlockZ() >> 4;
        int toX = event.getTo().getBlockX() >> 4;
        int toZ = event.getTo().getBlockZ() >> 4;

        if (fromX == toX && fromZ == toZ) return;

        // Trigger immediate check for this player on chunk boundary crossing
        // This reduces the delay between walking into a village and seeing the name
        plugin.getVillageManager().checkPlayer(player);
    }
}