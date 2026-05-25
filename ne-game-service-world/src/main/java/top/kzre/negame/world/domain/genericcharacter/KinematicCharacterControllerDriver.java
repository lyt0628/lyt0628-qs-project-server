package top.kzre.negame.world.domain.genericcharacter;

import top.kzre.neframework.engine.CharacterController;
import top.kzre.neframework.engine.ObjectBehaviourBase;

public class KinematicCharacterControllerDriver extends ObjectBehaviourBase {
    private CharacterController characterController;

    @Override
    public void start() {
        findController();
    }

    private void findController() {
        getGameObject().findComponent(CharacterController.class)
                .ifPresent(kcc -> characterController = kcc);
    }

    @Override
    public void update() {
        if (characterController == null) {
            findController();
            if (characterController == null) {
                return;
            }
        }
        float dt = getGameObject().getWorld().getDeltaTime();
        characterController.simulate(dt);
    }
}
