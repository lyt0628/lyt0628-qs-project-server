package top.kzre.negame.world.prefab.handler;

import top.kzre.neframework.engine.GameObject;
import top.kzre.neframework.engine.MeshHolder;
import top.kzre.negame.world.prefab.model.BehaviourModel;
import top.kzre.negame.world.prefab.model.BehaviourType;

public class MeshHolderHandler implements ComponentHandler {
    @Override
    public BehaviourType handledType() {
        return BehaviourType.MESH_HOLDER;
    }

    @Override
    public void apply(GameObject go, BehaviourModel model) {
        // 实际网格加载应在外部完成，这里仅添加占位组件
        go.addComponent(new MeshHolder(null)); // 后续可改进
    }
}