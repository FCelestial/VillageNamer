package top.miragedge.villagenamer.listener;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import top.miragedge.villagenamer.VillageNamerPlugin;
import top.miragedge.villagenamer.namegen.NameGenerator;
import top.miragedge.villagenamer.storage.VillageStorage;

public class BellListener implements Listener {
    private final VillageNamerPlugin plugin;

    public BellListener(VillageNamerPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBellPlace(BlockPlaceEvent event) {
        if (event.getBlock().getType() != Material.BELL) return;

        Block bell = event.getBlock();
        var world = bell.getWorld();
        int bx = bell.getX();
        int bz = bell.getZ();

        // Check if there are villagers nearby
        var nearby = world.getNearbyEntities(
                bell.getLocation().add(0.5, 0, 0.5), 30, 10, 30,
                e -> e instanceof Villager
        );

        if (nearby.isEmpty()) return;

        // Generate a settlement name
        String settlementKey = world.getUID().toString() + ":" + bx + ":" + bz;
        VillageStorage storage = plugin.getVillageStorage();

        if (storage.hasVillage(settlementKey)) return;

        String name = NameGenerator.generateVillageName();
        storage.setVillageName(settlementKey, name);

        // Notify the player
        event.getPlayer().sendMessage(
                Component.text("✦ ").color(NamedTextColor.LIGHT_PURPLE)
                        .append(Component.text("聚落「").color(NamedTextColor.WHITE))
                        .append(Component.text(name).color(NamedTextColor.GOLD))
                        .append(Component.text("」已建立！").color(NamedTextColor.WHITE))
        );
    }
}