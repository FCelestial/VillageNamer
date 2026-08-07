package top.miragedge.villagenamer.villager;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Villager;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import top.miragedge.villagenamer.VillageNamerPlugin;
import top.miragedge.villagenamer.namegen.NameGenerator;

public class VillagerNamer {
    private final VillageNamerPlugin plugin;
    private final NamespacedKey nameKey;

    public VillagerNamer(VillageNamerPlugin plugin) {
        this.plugin = plugin;
        this.nameKey = new NamespacedKey(plugin, "villager_name");
    }

    /**
     * Assign a random name to a villager.
     */
    public void nameVillager(Villager villager) {
        if (!plugin.getConfigManager().isVillagerNamingEnabled()) return;
        if (hasCustomName(villager)) return;
        // Don't overwrite names set by other plugins, datapacks, or player nametags
        if (villager.getCustomName() != null && !villager.getCustomName().isEmpty()) return;

        String format = plugin.getConfigManager().getNameFormat();
        String fullName = NameGenerator.generateVillagerName(format);
        applyName(villager, fullName);
    }

    /**
     * Assign a specific name to a villager.
     */
    public void nameVillager(Villager villager, String fullName) {
        if (!plugin.getConfigManager().isVillagerNamingEnabled()) return;
        applyName(villager, fullName);
    }

    /**
     * Apply the name to the villager entity and store in PDC.
     */
    private void applyName(Villager villager, String fullName) {
        // Set custom name
        villager.setCustomName(fullName);
        villager.setCustomNameVisible(plugin.getConfigManager().isNameAlwaysVisible());

        // Store in persistent data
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