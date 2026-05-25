package top.kzre.negame.world.prefab.handler;

import top.kzre.neframework.engine.GameObject;
import top.kzre.negame.world.prefab.model.BehaviourModel;
import top.kzre.negame.world.prefab.model.BehaviourType;

public interface ComponentHandler {
    /**
     * 该 Handler 负责的组件类型
     */
    BehaviourType handledType();

    /**
     * 将模型数据应用到 GameObject 上
     */
    void apply(GameObject go, BehaviourModel model);
}