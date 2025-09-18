package icu.lyt0628.qs.domain.item.weapon;

import icu.lyt0628.qs.domain.GameEntity;
import icu.lyt0628.qs.domain.item.UseWeaponSkillStage;

import java.util.List;

/**
 * 武器使用技能的外部状态
 * TODO 多键组合技
 * TODO 左右手武器特殊行为(二刀流，刀弓流 之类的)，约定由右手武器承担协同武器逻辑
 */
public interface WeaponSkillContext {
    /**
     * 客户端检测到的目标对象
     */
    List<GameEntity> getTargets();
    UseWeaponSkillStage getStage();
}
