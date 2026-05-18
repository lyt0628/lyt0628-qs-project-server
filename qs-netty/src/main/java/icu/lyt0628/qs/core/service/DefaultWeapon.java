package icu.lyt0628.qs.core.service;

import icu.lyt0628.qs.core.domain.item.WeaponBase;
import icu.lyt0628.qs.core.domain.item.WeaponModel;
import icu.lyt0628.qs.core.domain.item.WeaponSkillContext;

/**
 * 没有行动的 weapon，主要任务是用于作为 domain 去执行业务规则
 */
public class DefaultWeapon extends WeaponBase {
    public DefaultWeapon(String id, WeaponModel model) {
        super(id, model);
    }

    @Override
    public void lightAttack(WeaponSkillContext context) {

    }

    @Override
    public boolean equip() {
        return false;
    }

    @Override
    public void unequip() {

    }
}
