package icu.lyt0628.qs.core.domain.character.agent;

import icu.lyt0628.qs.core.domain.character.CharacterInitializerBase;
import icu.lyt0628.qs.core.domain.character.support.*;
import top.kzre.neframework.engine.ObjectBehaviourBase;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AgentCharacterInitializer extends CharacterInitializerBase {
    private final ApplicationContext context;

    public AgentCharacterInitializer(ApplicationContext context) {
        this.context = context;
    }

    @Override
    protected List<BehaviourView> getBehaviourViews() {
        return List.of(
                context.getBean(CharacterLocomotionView.class), // 游戏ai的移动控制，用根骨骼动画控制
                context.getBean(BehaviourExtensionView.class),
                context.getBean(CharacterDodgeView.class),
                context.getBean(CharacterHitView.class),
                context.getBean(CharacterExternalView.class)
        );
    }

    @Override
    protected ObjectBehaviourBase getController() {
        return context.getBean(AgentCharacter.class);
    }
}
