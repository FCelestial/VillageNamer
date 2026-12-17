package top.miragedge.villagenamer.villager;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Villager;
import top.miragedge.villagenamer.VillageNamerPlugin;
import top.miragedge.villagenamer.namegen.LastNames;
import top.miragedge.villagenamer.namegen.NameGenerator;

import java.util.List;

public class NameInheritance {
    private final VillageNamerPlugin plugin;

    public NameInheritance(VillageNamerPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Apply name inheritance for a baby villager.
     * Finds the nearest adult villager within 10 blocks and inherits the last name.
     */
    public void inheritName(Villager baby) {
        if (!plugin.getConfigManager().isVillagerNamingEnabled()) return;
        if (!plugin.getConfigManager().isInheritLastName()) {
            plugin.getVillagerNamer().nameVillager(baby);
            return;
        }

        // Find nearest adult villager
        List<Entity> nearby = baby.getNearbyEntities(10, 5, 10);
        Villager parent = null;

        for (Entity entity : nearby) {
            if (entity instanceof Villager adult && adult.isAdult()) {
                String parentName = plugin.getVillagerNamer().getNameFromPDC(adult);
                if (parentName != null) {
                    parent = adult;
                    break;
                }
            }
        }

        if (parent != null) {
            // Inherit last name from parent
            String parentName = plugin.getVillagerNamer().getNameFromPDC(parent);
            String lastName = NameGenerator.getLastName(parentName);
            // 「老王」「阿强」等昵称没有真实姓氏，直接随机取名
            if (!LastNames.isSurname(lastName)) {
                plugin.getVillagerNamer().nameVillager(baby);
                return;
            }
            String babyName = NameGenerator.generateBabyName(lastName);
            plugin.getVillagerNamer().nameVillager(baby, babyName);
        } else {
            // No parent found, generate random name
            plugin.getVillagerNamer().nameVillager(baby);
        }
    }
}