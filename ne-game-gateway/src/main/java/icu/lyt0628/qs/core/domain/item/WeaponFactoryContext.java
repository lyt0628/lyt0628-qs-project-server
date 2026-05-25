package icu.lyt0628.qs.core.domain.item;

import icu.lyt0628.qs.model.item.WeaponImplementType;
import icu.lyt0628.qs.model.item.WeaponModel;
import top.kzre.neframework.engine.GameObject;

public interface WeaponFactoryContext {
    /**
     * 给创建出来的武器的id
     */
    String getId();

    /**
     * 获取武器等级
     */
    int getLevel();

    int getExp();

    WeaponImplementType getImplementType();

    /**
     * 武器的类别id
     */
    String getClassId();

    // 额外的武器类型信息
    WeaponModel getModel();

    /**
     * 作为宿主角色的entity
     */
    GameObject getGameObject();

    String getModule();
}
