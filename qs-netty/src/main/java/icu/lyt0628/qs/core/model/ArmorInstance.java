package icu.lyt0628.qs.core.model;



/**
 * 防具实例完整数据（实例数据 + 模型数据）
 */
public record ArmorInstance(
        String id,
        String classId,
        icu.lyt0628.qs.model.item.ArmorType armorType,          // ArmorType 枚举值
        icu.lyt0628.qs.model.item.ArmorSlot slot,               // ArmorSlot 枚举值
        int level,
        int exp,
        float healthPercent,
        float defensePercent,
        float magicDefensePercent
) {}