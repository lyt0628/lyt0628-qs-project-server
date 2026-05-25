package top.kzre.negame.world.prefab.handler;

import top.kzre.neframework.engine.GameObject;
import top.kzre.neframework.engine.MeshCollider;
import top.kzre.negame.world.prefab.model.BehaviourModel;
import top.kzre.negame.world.prefab.model.BehaviourType;

public class MeshColliderHandler implements ComponentHandler {
    @Override
    public BehaviourType handledType() {
        return BehaviourType.MESH_COLLIDER;
    }

    @Override
    public void apply(GameObject go, BehaviourModel model) {
        go.addComponent(new MeshCollider());
    }
}