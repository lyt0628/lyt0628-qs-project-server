package icu.lyt0628.qs.domain.story;

import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.core.world.components.KinematicCharacterController;
import icu.lyt0628.qs.domain.character.domain.generic.GenericCharacterController;
import icu.lyt0628.qs.domain.util.MoveSyncSender;
import org.springframework.stereotype.Component;

@Component
public class GenericCharacterStoryEntityExecutor implements StoryEntityExecutor{

    @Override
    public void beginControl(GameObject go) {
        // 禁用同步
        MoveSyncSender moveSyncSender = go.getComponent(MoveSyncSender.class);
        moveSyncSender.disable();

        // 转移到为外部控制状态，所有状态都必须转移过来，但是请不要让死亡这种终极状态过来，因为出去只能通到 locomotion 故事点
        GenericCharacterController controller = go.getComponent(GenericCharacterController.class);
        controller.beginExternalControl();

        KinematicCharacterController characterController = go.getComponent(KinematicCharacterController.class);
        characterController.disable();
    }

    @Override
    public void endControl(GameObject go) {
        MoveSyncSender moveSyncSender = go.getComponent(MoveSyncSender.class);
        moveSyncSender.enable();

        GenericCharacterController controller = go.getComponent(GenericCharacterController.class);
        controller.endExternalControl();

        KinematicCharacterController characterController = go.getComponent(KinematicCharacterController.class);
        characterController.enable();
    }
}
