package icu.lyt0628.qs.model.item;

import java.util.HashSet;
import java.util.Set;

public enum ArmorSlot {
    HEAD(1 << 0),
    Chest(1 << 1),
    LEGS(1 << 2),
    FEET(1 << 3);

    private final int mask;

    ArmorSlot(int mask) {
        this.mask = mask;
    }

    public int getMask() {
        return mask;
    }

    /**
     * 根据掩码值返回对应的单个槽位（掩码必须恰好匹配某一个槽位）。
     * 如果掩码不代表单个槽位（如0、组合值或无效位），则返回 null。
     */
    public static ArmorSlot fromMask(int mask) {
        for (ArmorSlot slot : values()) {
            if (slot.mask == mask) {
                return slot;
            }
        }
        return null;
    }

    /**
     * 将多个槽位组合成一个掩码值
     */
    public static int combine(ArmorSlot... slots) {
        int result = 0;
        for (ArmorSlot slot : slots) {
            result |= slot.mask;
        }
        return result;
    }

    /**
     * 检查掩码中是否包含指定槽位
     */
    public static boolean hasSlot(int mask, ArmorSlot slot) {
        return (mask & slot.mask) != 0;
    }

    /**
     * 获取掩码中包含的所有槽位
     */
    public static Set<ArmorSlot> getSlots(int mask) {
        Set<ArmorSlot> slots = new HashSet<>();
        for (ArmorSlot slot : values()) {
            if ((mask & slot.mask) != 0) {
                slots.add(slot);
            }
        }
        return slots;
    }
}