package top.kzre.negame.world.prefab.handler;

import top.kzre.neframework.engine.CapsuleCollider;
import top.kzre.neframework.engine.GameObject;
import top.kzre.negame.world.prefab.model.BehaviourModel;
import top.kzre.negame.world.prefab.model.BehaviourType;

public class CapsuleColliderHandler implements ComponentHandler {
    @Override
    public BehaviourType handledType() {
        return BehaviourType.CAPSULE_COLLIDER;
    }

    @Override
    public void apply(GameObject go, BehaviourModel model) {
        top.kzre.negame.world.prefab.model.CapsuleCollider capModel =
                (top.kzre.negame.world.prefab.model.CapsuleCollider) model;
        CapsuleCollider collider = new CapsuleCollider();
        collider.setHeight(capModel.getHeight());
        collider.setRadius(capModel.getRadius());
        collider.setCenter(capModel.getCenter());
        collider.setCollisionGroup(capModel.getGroup());
        collider.setCollisionMask(capModel.getMask());
        go.addComponent(collider);
    }
}