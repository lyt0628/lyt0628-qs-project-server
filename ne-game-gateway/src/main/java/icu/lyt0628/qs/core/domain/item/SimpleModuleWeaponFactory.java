package icu.lyt0628.qs.core.domain.item;

import icu.lyt0628.qs.core.domain.character.support.BehaviourModuleProvider;
import icu.lyt0628.qs.core.domain.character.support.BehaviourModuleSpec;
import icu.lyt0628.qs.model.item.WeaponLevel;
import org.springframework.stereotype.Component;
import top.kzre.neframework.engine.GameObject;

/**
 * 用简单模组方式实现的武器
 */
@Component
public class SimpleModuleWeaponFactory implements WeaponFactory {
    @Override
    public Weapon getWeapon(WeaponFactoryContext context) {
        GameObject go = context.getGameObject();
        BehaviourModuleProvider moduleProvider = go.requireComponent(BehaviourModuleProvider.class);
        BehaviourModuleSpec module = moduleProvider.getBehaviourModule(context.getModule());
        String weaponId = context.getId();
        int level = context.getLevel();
        int exp = context.getExp();

        var m = context.getModel();
        WeaponLevel l = m.getLevels().get(level - 1);
        var model = new WeaponModel(m.getClassId(), m.getType(),
                l.getAttackPower(), l.getAttackPercent(),
                l.getMagicPower(), l.getMagicPercent(),
                l.getCriticalRate(), level, exp);

        return new SimpleModuleWeapon(weaponId, model, module);
    }


}
