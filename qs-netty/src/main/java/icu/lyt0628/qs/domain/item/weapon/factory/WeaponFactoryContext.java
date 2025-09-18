package icu.lyt0628.qs.domain.item.weapon.factory;

import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.model.item.WeaponImplementType;
import icu.lyt0628.qs.model.item.WeaponModel;

public interface WeaponFactoryContext {
    /**
     * 给创建出来的武器的id
     */
    String getId();
    WeaponImplementType getImplementType();
    /**
     * 武器的类别id
     */
    String getClassId();
    // 额外的武器信息，像是武器等级，词条属性之类的信息
    WeaponModel getModel();

    /**
     * 作为宿主角色的entity
     */
    GameObject getGameObject();

}
