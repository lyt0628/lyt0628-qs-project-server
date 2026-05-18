package icu.lyt0628.qs.core.domain.item;

import icu.lyt0628.qs.model.item.WeaponType;

public record WeaponModel(
        String classId,
        WeaponType type,
        float attackPower,
        float attackPercent,
        float magicPower,
        float magicPercent,
        float criticalRate,
        int level, int exp
) {

}
