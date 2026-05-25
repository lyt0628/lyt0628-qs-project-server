package top.kzre.negame.world.prefab.handler;

import top.kzre.neframework.engine.GameObject;
import top.kzre.neframework.engine.KinematicCharacterController;
import top.kzre.negame.world.prefab.model.BehaviourModel;
import top.kzre.negame.world.prefab.model.BehaviourType;

public class KinematicCharacterControllerHandler implements ComponentHandler {
    @Override
    public BehaviourType handledType() {
        return BehaviourType.KINEMATIC_CHARACTER_CONTROLLER;
    }

    @Override
    public void apply(GameObject go, BehaviourModel model) {
        go.addComponent(new KinematicCharacterController());
    }
}