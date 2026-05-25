package icu.lyt0628.qs.core.util;

/**
 * 位掩码工具类（long 类型，支持最多 64 个标记）
 * 用于 ECS 中组件类型管理、权限控制等场景。
 */
public final class BitMaskUtils {
    // 最大支持的位数（long 为 64 位）
    public static final int MAX_BITS = 64;

    private BitMaskUtils() {
    } // 禁止实例化

    /**
     * 根据位索引创建掩码（索引范围 0~63）
     *
     * @param bitIndex 位索引（0 表示最低位）
     * @return 对应的掩码值
     */
    public static long of(int bitIndex) {
        if (bitIndex < 0 || bitIndex >= MAX_BITS) {
            throw new IllegalArgumentException("Bit index out of range: " + bitIndex);
        }
        return 1L << bitIndex;
    }

    /**
     * 根据多个位索引创建组合掩码
     *
     * @param bitIndices 位索引数组
     * @return 组合后的掩码
     */
    public static long of(int... bitIndices) {
        long mask = 0L;
        for (int idx : bitIndices) {
            mask |= of(idx);
        }
        return mask;
    }

    /**
     * 检查掩码中是否包含指定的位
     *
     * @param mask 原掩码
     * @param bit  要检查的位（单一位掩码）
     * @return 若包含则返回 true
     */
    public static boolean has(long mask, long bit) {
        return (mask & bit) == bit;
    }

    /**
     * 检查掩码中是否包含任意一个指定的位（至少一个）
     *
     * @param mask 原掩码
     * @param bits 要检查的位组合
     * @return 若至少包含一个则返回 true
     */
    public static boolean hasAny(long mask, long bits) {
        return (mask & bits) != 0;
    }

    /**
     * 检查掩码中是否包含所有指定的位
     *
     * @param mask 原掩码
     * @param bits 要检查的位组合
     * @return 若包含全部则返回 true
     */
    public static boolean hasAll(long mask, long bits) {
        return (mask & bits) == bits;
    }

    /**
     * 向掩码中添加一个或多个位
     *
     * @param mask 原掩码
     * @param bits 要添加的位组合
     * @return 新的掩码
     */
    public static long add(long mask, long bits) {
        return mask | bits;
    }

    /**
     * 从掩码中移除一个或多个位
     *
     * @param mask 原掩码
     * @param bits 要移除的位组合
     * @return 新的掩码
     */
    public static long remove(long mask, long bits) {
        return mask & ~bits;
    }

    /**
     * 获取两个掩码的交集
     *
     * @param a 掩码 A
     * @param b 掩码 B
     * @return 交集掩码
     */
    public static long intersect(long a, long b) {
        return a & b;
    }

    /**
     * 获取两个掩码的并集
     *
     * @param a 掩码 A
     * @param b 掩码 B
     * @return 并集掩码
     */
    public static long union(long a, long b) {
        return a | b;
    }

    /**
     * 获取掩码中所有位的索引列表（用于调试）
     *
     * @param mask 掩码
     * @return 位索引列表（升序）
     */
    public static int[] getBitIndices(long mask) {
        int[] indices = new int[Long.bitCount(mask)];
        int pos = 0;
        for (int i = 0; i < MAX_BITS; i++) {
            if ((mask & (1L << i)) != 0) {
                indices[pos++] = i;
            }
        }
        return indices;
    }

    /**
     * 将掩码转换为二进制字符串（仅显示有效位，便于调试）
     *
     * @param mask 掩码
     * @return 二进制字符串（高位在左）
     */
    public static String toBinaryString(long mask) {
        return String.format("%64s", Long.toBinaryString(mask)).replace(' ', '0');
    }
}