package icu.lyt0628.qs.domain.item.weapon.factory;

import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.domain.character.view.support.BehaviourModuleProvider;
import icu.lyt0628.qs.domain.character.view.support.BehaviourModuleSpec;
import icu.lyt0628.qs.domain.item.Weapon;
import icu.lyt0628.qs.domain.item.weapon.SimpleModuleWeapon;
import icu.lyt0628.qs.domain.item.weapon.WeaponModel;
import org.springframework.stereotype.Component;

/**
 * 用简单模组方式实现的武器
 */
@Component
public class SimpleModuleWeaponFactory implements WeaponFactory{
    @Override
    public Weapon getWeapon(WeaponFactoryContext context) {
        GameObject go = context.getGameObject();
        BehaviourModuleProvider moduleProvider = go.getComponent(BehaviourModuleProvider.class);
        BehaviourModuleSpec module = moduleProvider.require(formatModuleId(context.getClassId()));
        String weaponId = context.getId();
        var m = context.getModel();
        var model = new WeaponModel(m.getClassId(), m.getType());

        return new SimpleModuleWeapon(weaponId, model, module);
    }

    /// 我们所有的 模组武器都使用 Lua 完成
    private static String formatModuleId(String weaponClassId){
        return "lmw_" + weaponClassId;
    }
}
