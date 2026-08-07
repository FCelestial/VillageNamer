package top.miragedge.villagenamer.namegen;

import java.util.concurrent.ThreadLocalRandom;

public final class NameGenerator {

    private NameGenerator() {}

    /**
     * Generate a random village name (Chinese style, e.g. "青石村", "桃源镇")
     */
    public static String generateVillageName() {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        String prefix = FantasyNames.PREFIXES[rng.nextInt(FantasyNames.PREFIX_COUNT)];
        String suffix = FantasyNames.SUFFIXES[rng.nextInt(FantasyNames.SUFFIX_COUNT)];
        String type = FantasyNames.VILLAGE_TYPES[rng.nextInt(FantasyNames.VILLAGE_TYPES.length)];
        return prefix + suffix + type;
    }

    /**
     * Generate a random villager name (Chinese style, e.g. "王小明")
     */
    public static String generateVillagerName() {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        String last = LastNames.NAMES[rng.nextInt(LastNames.COUNT)];
        String first = FirstNames.NAMES[rng.nextInt(FirstNames.COUNT)];
        return last + first;
    }

    /**
     * Generate a villager name with a specific format.
     * @param format supports {last}, {first} placeholders
     */
    public static String generateVillagerName(String format) {
        if (format == null || format.isEmpty()) return generateVillagerName();
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        String last = LastNames.NAMES[rng.nextInt(LastNames.COUNT)];
        String first = FirstNames.NAMES[rng.nextInt(FirstNames.COUNT)];
        return format.replace("{last}", last).replace("{first}", first);
    }

    /**
     * Extract the last name (family name) from a full Chinese name.
     * Chinese surnames are 1 character, so just take the first char.
     */
    public static String getLastName(String fullName) {
        if (fullName == null || fullName.isEmpty()) return "王";
        return fullName.substring(0, Math.min(1, fullName.length()));
    }

    /**
     * Generate a baby villager name that inherits the family name.
     */
    public static String generateBabyName(String parentLastName) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        String first = FirstNames.NAMES[rng.nextInt(FirstNames.COUNT)];
        String last = parentLastName != null ? parentLastName : LastNames.NAMES[rng.nextInt(LastNames.COUNT)];
        return last + "小" + first;
    }
}