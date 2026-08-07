package top.miragedge.villagenamer.village;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.entity.Player;
import top.miragedge.villagenamer.VillageNamerPlugin;

import java.time.Duration;

public class VillageDisplay {
    private final VillageNamerPlugin plugin;

    public VillageDisplay(VillageNamerPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Show a village name as a subtitle to the player.
     * Thread-safe: called from main thread via runTask().
     */
    public void showVillageName(Player player, String villageName) {
        if (!player.isOnline()) return;

        int durationTicks = plugin.getConfigManager().getVillageDisplayDuration();
        long durationMs = durationTicks * 50L;

        Component subtitle = Component.text("✦ " + villageName + " ✦")
                .color(NamedTextColor.LIGHT_PURPLE);

        Title title = Title.title(
                Component.empty(),
                subtitle,
                Title.Times.times(
                        Duration.ofMillis(500),
                        Duration.ofMillis(durationMs),
                        Duration.ofMillis(1000)
                )
        );

        player.showTitle(title);
    }

    /**
     * Clear the village name display for a player.
     */
    public void clearVillageName(Player player) {
        if (player.isOnline()) {
            player.clearTitle();
        }
    }
}