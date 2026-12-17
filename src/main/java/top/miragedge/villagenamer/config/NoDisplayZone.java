package top.miragedge.villagenamer.config;

import org.bukkit.World;

import java.util.Map;

/**
 * 村庄提示屏蔽区域：指定世界内的一块圆形或方形范围（如主城区域）。
 * <p>
 * 配置示例（二选一）：
 * <pre>
 * village:
 *   no-display-zones:
 *     # 圆形：以 (0,0) 为中心、半径 800 格
 *     - world: world
 *       center-x: 0
 *       center-z: 0
 *       radius: 800
 *
 *     # 方形：|x| &lt;= 800 且 |z| &lt;= 800
 *     - world: world
 *       min-x: -800
 *       max-x: 800
 *       min-z: -800
 *       max-z: 800
 * </pre>
 */
public final class NoDisplayZone {
    private final String worldName;
    private final double centerX;
    private final double centerZ;
    private final double radius; // >0 表示按圆形判断
    private final boolean square;
    private final double minX;
    private final double maxX;
    private final double minZ;
    private final double maxZ;

    private NoDisplayZone(String worldName, double centerX, double centerZ, double radius,
                          boolean square, double minX, double maxX, double minZ, double maxZ) {
        this.worldName = worldName;
        this.centerX = centerX;
        this.centerZ = centerZ;
        this.radius = radius;
        this.square = square;
        this.minX = minX;
        this.maxX = maxX;
        this.minZ = minZ;
        this.maxZ = maxZ;
    }

    /** 从 YAML map 解析区域；配置不完整时返回 null。 */
    public static NoDisplayZone parse(Map<?, ?> map) {
        Object world = map.get("world");
        if (!(world instanceof String worldName) || worldName.isBlank()) return null;

        double centerX = getDouble(map, "center-x", 0.0);
        double centerZ = getDouble(map, "center-z", 0.0);
        double radius = getDouble(map, "radius", -1.0);

        double minX = getDouble(map, "min-x", Double.NaN);
        double maxX = getDouble(map, "max-x", Double.NaN);
        double minZ = getDouble(map, "min-z", Double.NaN);
        double maxZ = getDouble(map, "max-z", Double.NaN);
        boolean square = !Double.isNaN(minX) && !Double.isNaN(maxX)
                && !Double.isNaN(minZ) && !Double.isNaN(maxZ);

        if (radius <= 0 && !square) return null;
        return new NoDisplayZone(worldName, centerX, centerZ, radius, square, minX, maxX, minZ, maxZ);
    }

    private static double getDouble(Map<?, ?> map, String key, double fallback) {
        Object v = map.get(key);
        if (v instanceof Number n) return n.doubleValue();
        if (v instanceof String s) {
            try {
                return Double.parseDouble(s.trim());
            } catch (NumberFormatException ignored) {
                return fallback;
            }
        }
        return fallback;
    }

    /** 判断坐标 (x, z) 是否位于该屏蔽区域内。 */
    public boolean contains(World world, double x, double z) {
        if (!world.getName().equalsIgnoreCase(worldName)) return false;
        if (radius > 0) {
            double dx = x - centerX;
            double dz = z - centerZ;
            return dx * dx + dz * dz <= radius * radius;
        }
        if (square) {
            return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
        }
        return false;
    }

    public String getWorldName() {
        return worldName;
    }
}
