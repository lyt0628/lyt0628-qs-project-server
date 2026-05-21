package icu.lyt0628.qs.core.model;

import icu.lyt0628.qs.model.item.Weapon;
import icu.lyt0628.qs.model.item.WeaponLevel;
import icu.lyt0628.qs.model.item.WeaponModel;
import lombok.Getter;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 武器实例的完整运行时数据，由 Weapon 实例和 WeaponModel 组合计算得出。
 */
@Getter

public class WeaponInstance {
    private final String id;
    private final String classId;
    private final int level;
    private final int exp;
    private final float attackPower;
    private final float magicPower;
    private final float attackPercent;
    private final float magicPercent;
    private final float criticalRate;

    public WeaponInstance(Weapon weapon, WeaponModel model) {
        this.id = weapon.getId();
        this.classId = weapon.getClassId();
        this.level = weapon.getLevel() != null ? weapon.getLevel() : 1;
        this.exp = weapon.getExp();

        // 将 levels 列表转换为以等级为 key 的 Map，便于快速查找
        Map<Integer, WeaponLevel> levelMap = model.getLevels().stream()
                .collect(Collectors.toMap(WeaponLevel::getLevel, Function.identity()));

        WeaponLevel levelData = levelMap.get(this.level);
        if (levelData == null) {
            throw new IllegalArgumentException(
                    String.format("武器模型 %s 中没有定义等级 %d 的数据", model.getClassId(), this.level)
            );
        }

        this.attackPower = levelData.getAttackPower();
        this.magicPower = levelData.getMagicPower();
        this.attackPercent = levelData.getAttackPercent();
        this.magicPercent = levelData.getMagicPercent();
        this.criticalRate = levelData.getCriticalRate();
    }

    public static WeaponInstance of(Weapon weapon, WeaponModel model) {
        return new WeaponInstance(weapon, model);
    }
}