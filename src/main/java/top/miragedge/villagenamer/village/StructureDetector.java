package top.miragedge.villagenamer.village;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.World;
import org.bukkit.generator.structure.GeneratedStructure;
import org.bukkit.generator.structure.Structure;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public final class StructureDetector {

    private static final Structure[] VANILLA_VILLAGE_TYPES = {
            Structure.VILLAGE_DESERT,
            Structure.VILLAGE_PLAINS,
            Structure.VILLAGE_SAVANNA,
            Structure.VILLAGE_SNOWY,
            Structure.VILLAGE_TAIGA
    };

    private static Structure[] allVillageTypes = null;

    private StructureDetector() {}

    /**
     * Initialize the structure type cache.
     * Scans the registry for all village-like structures, including custom ones from datapacks.
     * Must be called after server is fully loaded (in onEnable).
     */
    @SuppressWarnings({"deprecation", "removal"}) // getKey() 在 1.21.4 中标记 forRemoval，但当前版本仍可用
    public static void init() {
        List<Structure> villageStructures = new ArrayList<>();
        villageStructures.addAll(List.of(VANILLA_VILLAGE_TYPES));

        // Scan registry for custom village-like structures from datapacks
        try {
            var registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.STRUCTURE);
            for (Structure structure : registry) {
                if (villageStructures.contains(structure)) continue;
                // Heuristic: check if the structure key suggests it's a village
                String key = structure.getKey().getKey().toLowerCase();
                if (key.contains("village") || key.contains("town") || key.contains("settlement")) {
                    villageStructures.add(structure);
                }
            }
        } catch (Exception ignored) {
            // Registry API unavailable, fall back to vanilla only
        }

        allVillageTypes = villageStructures.toArray(new Structure[0]);
    }

    /**
     * Find a village structure at the given chunk coordinates.
     * Supports both vanilla villages and custom structures from datapacks.
     */
    public static Optional<GeneratedStructure> findVillageAt(World world, int chunkX, int chunkZ) {
        if (allVillageTypes == null) init();
        for (Structure type : allVillageTypes) {
            Collection<GeneratedStructure> structures = world.getStructures(chunkX, chunkZ, type);
            if (!structures.isEmpty()) {
                return structures.stream().findFirst();
            }
        }
        return Optional.empty();
    }

    /**
     * Check if a player is inside a village structure's bounding box.
     */
    public static boolean isInsideVillage(Player player, GeneratedStructure structure) {
        return structure.getBoundingBox().contains(player.getLocation().toVector());
    }

    /**
     * Generate a unique key for a village structure.
     * Format: "world_uuid:centerX:centerZ"
     */
    public static String getVillageKey(World world, GeneratedStructure structure) {
        return world.getUID().toString() + ":" +
                (int) structure.getBoundingBox().getCenterX() + ":" +
                (int) structure.getBoundingBox().getCenterZ();
    }

    /**
     * Get all detected village structure types (vanilla + custom).
     */
    public static Structure[] getAllVillageTypes() {
        if (allVillageTypes == null) init();
        return allVillageTypes.clone();
    }
}