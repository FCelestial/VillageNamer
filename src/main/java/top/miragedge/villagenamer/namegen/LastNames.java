package top.miragedge.villagenamer.namegen;

/**
 * 常见中文姓氏库（单字姓）。
 */
public final class LastNames {
    public static final String[] NAMES = {
        "张", "王", "李", "赵", "刘",
        "陈", "杨", "黄", "吴", "周",
        "徐", "孙", "马", "朱", "胡",
        "林", "郭", "何", "高", "罗",
        "郑", "梁", "谢", "宋", "唐",
        "韩", "曹", "许", "邓", "冯",
        "萧", "程", "袁", "彭", "苏",
        "魏", "严", "华", "金", "陶",
        "姜", "邹", "喻", "柏", "窦",
        "章", "云", "潘", "葛", "奚",
        "范", "郎", "鲁", "韦", "昌",
        "苗", "凤", "花", "方", "俞",
        "任", "柳", "鲍", "史", "费",
        "廉", "岑", "薛", "雷", "贺",
        "倪", "汤", "滕", "殷", "毕",
        "郝", "安", "常", "乐", "于",
        "时", "傅", "皮", "卞", "齐",
        "康", "伍", "余", "元", "卜",
        "顾", "孟", "平", "计", "成",
        "戴", "谈", "茅", "庞", "熊"
    };

    public static final int COUNT = NAMES.length;

    private LastNames() {}

    /**
     * 判断给定字符串是否以本库中的真实姓氏开头。
     * 用于甄别「老王」「阿强」这类昵称，避免把小村民的名字继承成「老小康」。
     */
    public static boolean isSurname(String value) {
        if (value == null || value.isEmpty()) return false;
        char c = value.charAt(0);
        for (String surname : NAMES) {
            if (surname.charAt(0) == c) return true;
        }
        return false;
    }
}
