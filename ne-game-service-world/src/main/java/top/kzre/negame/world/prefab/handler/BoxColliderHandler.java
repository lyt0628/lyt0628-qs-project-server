package top.kzre.negame.world.prefab.handler;

import top.kzre.neframework.engine.BoxCollider;
import top.kzre.neframework.engine.GameObject;
import top.kzre.negame.world.prefab.model.BehaviourModel;
import top.kzre.negame.world.prefab.model.BehaviourType;

public class BoxColliderHandler implements ComponentHandler {
    @Override
    public BehaviourType handledType() {
        return BehaviourType.BOX_COLLIDER;
    }

    @Override
    public void apply(GameObject go, BehaviourModel model) {
        top.kzre.negame.world.prefab.model.BoxCollider boxModel =
                (top.kzre.negame.world.prefab.model.BoxCollider) model;
        BoxCollider boxCollider = new BoxCollider();
        boxCollider.setHalfExtents(boxModel.getHalfExtents());
        boxCollider.setCollisionGroup(boxModel.getGroup());
        boxCollider.setCollisionMask(boxModel.getMask());
        go.addComponent(boxCollider);
    }
}