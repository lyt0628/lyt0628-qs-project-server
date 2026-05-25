package icu.lyt0628.qs.core.domain.story;

import icu.lyt0628.qs.core.domain.character.generic.GenericCharacter;
import icu.lyt0628.qs.core.domain.util.MoveSyncSender;
import org.springframework.stereotype.Component;
import top.kzre.neframework.engine.AbstractObjectBehaviour;
import top.kzre.neframework.engine.GameObject;
import top.kzre.neframework.engine.KinematicCharacterController;

import java.util.Optional;

@Component
public class GenericCharacterStoryEntityExecutor implements StoryEntityExecutor {

    @Override
    public void beginControl(GameObject go) {
        // 禁用同步
        Optional<MoveSyncSender> moveSyncSenderOptional = go.findComponent(MoveSyncSender.class);
        moveSyncSenderOptional.ifPresent(AbstractObjectBehaviour::disable);


        // 转移到为外部控制状态，所有状态都必须转移过来，但是请不要让死亡这种终极状态过来，因为出去只能通到 locomotion 故事点
        GenericCharacter controller = go.requireComponent(GenericCharacter.class);
        controller.beginExternalControl();

        KinematicCharacterController characterController = go.requireComponent(KinematicCharacterController.class);
        characterController.disable();
    }

    @Override
    public void endControl(GameObject go) {
        MoveSyncSender moveSyncSender = go.requireComponent(MoveSyncSender.class);
        moveSyncSender.enable();

        GenericCharacter controller = go.requireComponent(GenericCharacter.class);
        controller.endExternalControl();

        KinematicCharacterController characterController = go.requireComponent(KinematicCharacterController.class);
        characterController.enable();
    }
}
