package icu.lyt0628.qs.core.domain.item;

import icu.lyt0628.qs.model.item.PropImplementType;
import top.kzre.neframework.engine.GameObject;

public interface PropFactoryContext {
    String getPropId(); // propId 就只是指 classId , prop 没有实例级别数据

    GameObject getGameObject();

    PropImplementType getImplementType();

    String getModule();

    PropModel getModel();

}
