package icu.lyt0628.qs.core.domain.item;

import top.kzre.neframework.engine.GameObject;
import icu.lyt0628.qs.model.item.PropImplementType;

public interface PropFactoryContext {
    String getPropId(); // propId 就只是指 classId , prop 没有实例级别数据
    GameObject getGameObject();
    PropImplementType getImplementType();
    String getModule();
    PropModel getModel();

}
