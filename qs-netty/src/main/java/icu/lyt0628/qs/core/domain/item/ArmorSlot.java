//package icu.lyt0628.qs.core.domain.item;
//
//public enum ArmorSlot {
//    HEAD(1 << 0),
//    BODY(1 << 1),
//    LEG(1 << 2),
//    FOOT(1 << 3);
//
//    private final int mask;
//
//    ArmorSlot(int mask) {
//        this.mask = mask;
//    }
//
//    public int getMask() {
//        return mask;
//    }
//
//    /**
//     * 将多个槽位组合成一个掩码值
//     */
//    public static int combine(ArmorSlot... slots) {
//        int result = 0;
//        for (ArmorSlot slot : slots) {
//            result |= slot.mask;
//        }
//        return result;
//    }
//
//    /**
//     * 检查掩码中是否包含指定槽位
//     */
//    public static boolean hasSlot(int mask, ArmorSlot slot) {
//        return (mask & slot.mask) != 0;
//    }
//
//    /**
//     * 获取掩码中包含的所有槽位
//     */
//    public static java.util.Set<ArmorSlot> getSlots(int mask) {
//        java.util.Set<ArmorSlot> slots = new java.util.HashSet<>();
//        for (ArmorSlot slot : values()) {
//            if ((mask & slot.mask) != 0) {
//                slots.add(slot);
//            }
//        }
//        return slots;
//    }
//}