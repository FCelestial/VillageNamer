package top.miragedge.villagenamer.namegen;

import java.util.concurrent.ThreadLocalRandom;

/**
 * 随机名称生成器。
 * <p>
 * 所有方法均为线程安全、纯内存随机，可安全地在异步线程调用。
 */
public final class NameGenerator {

    private NameGenerator() {}

    /**
     * 生成一个顺口、有逻辑的中式村庄名。
     * <p>
     * 模板（按概率分布）：
     * <ul>
     *   <li>单字修饰 + 单字地形 + 类型：青石村 / 白水镇</li>
     *   <li>双字自然词 + 类型：明月镇 / 石桥村</li>
     *   <li>双字自然词 + 单字地形 + 类型：明月山庄</li>
     * </ul>
     */
    public static String generateVillageName() {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        String type = FantasyNames.VILLAGE_TYPES[rng.nextInt(FantasyNames.TYPE_COUNT)];
        int roll = rng.nextInt(100);
        if (roll < 45) {
            // 青石村：单字前缀 + 单字地形 + 类型
            return generateModifierName(type, rng);
        } else if (roll < 80) {
            // 明月镇 / 石桥村
            return FantasyNames.NATURE_WORDS[rng.nextInt(FantasyNames.NATURE_WORDS_COUNT)] + type;
        } else {
            // 明月山庄：双字词 + 单字地形 + 类型
            return generateCompoundName(type, rng);
        }
    }

    /** 模板一：修饰前缀 + 地形后缀 + 类型（青石村），避免「峰峰村」这类同字叠用 */
    private static String generateModifierName(String type, ThreadLocalRandom rng) {
        for (int attempt = 0; attempt < 8; attempt++) {
            String prefix = FantasyNames.PREFIXES[rng.nextInt(FantasyNames.PREFIX_COUNT)];
            String suffix = FantasyNames.SUFFIXES[rng.nextInt(FantasyNames.SUFFIX_COUNT)];
            if (prefix.charAt(0) != suffix.charAt(0) && !suffix.equals(type)) {
                return prefix + suffix + type;
            }
        }
        return FantasyNames.PREFIXES[rng.nextInt(FantasyNames.PREFIX_COUNT)]
                + FantasyNames.SUFFIXES[rng.nextInt(FantasyNames.SUFFIX_COUNT)] + type;
    }

    /** 模板三：双字自然词 + 地形后缀 + 类型（明月山庄），避免与词尾同字（银滩滩村） */
    private static String generateCompoundName(String type, ThreadLocalRandom rng) {
        for (int attempt = 0; attempt < 8; attempt++) {
            String word = FantasyNames.NATURE_WORDS[rng.nextInt(FantasyNames.NATURE_WORDS_COUNT)];
            String suffix = FantasyNames.SUFFIXES[rng.nextInt(FantasyNames.SUFFIX_COUNT)];
            if (word.charAt(word.length() - 1) != suffix.charAt(0) && !suffix.equals(type)) {
                return word + suffix + type;
            }
        }
        return FantasyNames.NATURE_WORDS[rng.nextInt(FantasyNames.NATURE_WORDS_COUNT)]
                + FantasyNames.SUFFIXES[rng.nextInt(FantasyNames.SUFFIX_COUNT)] + type;
    }

    /**
     * 生成随机村民名（中式全名），如「张小明」「张伟」；
     * 小概率出现「老王」「阿强」「小芳」这类口语化昵称，让名字更顺口、更有生活气息。
     */
    public static String generateVillagerName() {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        String last = LastNames.NAMES[rng.nextInt(LastNames.COUNT)];
        int roll = rng.nextInt(100);
        if (roll < 8) {
            // 口语化昵称：老王
            return "老" + last;
        }
        if (roll < 20) {
            // 口语化昵称：阿强 / 小芳
            String base = FirstNames.SINGLE_NAMES[rng.nextInt(FirstNames.SINGLE_NAMES_COUNT)];
            return (rng.nextBoolean() ? "阿" : "小") + base;
        }
        if (roll < 55) {
            // 单字名：张伟
            return last + FirstNames.SINGLE_NAMES[rng.nextInt(FirstNames.SINGLE_NAMES_COUNT)];
        }
        // 双字名：张小明
        return last + FirstNames.NAMES[rng.nextInt(FirstNames.COUNT)];
    }

    /**
     * 按指定格式生成村民名。
     *
     * @param format 支持 {last}=姓、{first}=名 占位符
     */
    public static String generateVillagerName(String format) {
        if (format == null || format.isEmpty()) return generateVillagerName();
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        String last = LastNames.NAMES[rng.nextInt(LastNames.COUNT)];
        String first = rng.nextInt(100) < 40
                ? FirstNames.SINGLE_NAMES[rng.nextInt(FirstNames.SINGLE_NAMES_COUNT)]
                : FirstNames.NAMES[rng.nextInt(FirstNames.COUNT)];
        return format.replace("{last}", last).replace("{first}", first);
    }

    /**
     * 从完整中文名中提取姓氏（单字姓取首字）。
     */
    public static String getLastName(String fullName) {
        if (fullName == null || fullName.isEmpty()) return "王";
        return fullName.substring(0, Math.min(1, fullName.length()));
    }

    /**
     * 生成小村民名：继承父姓，按「张小伟」式乳名生成。
     */
    public static String generateBabyName(String parentLastName) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        String last = (parentLastName != null && !parentLastName.isEmpty())
                ? parentLastName
                : LastNames.NAMES[rng.nextInt(LastNames.COUNT)];
        return last + "小" + FirstNames.BABY_NAMES[rng.nextInt(FirstNames.BABY_NAMES_COUNT)];
    }
}