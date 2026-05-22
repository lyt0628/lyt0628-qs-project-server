package icu.lyt0628.qs.core.domain.character.generic;

import icu.lyt0628.qs.core.domain.character.CharacterInitializerBase;
import icu.lyt0628.qs.core.domain.character.support.*;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import top.kzre.neframework.engine.ObjectBehaviourBase;

import java.util.List;

@Component
public final class GenericCharacterInitializer extends CharacterInitializerBase {
    private final ApplicationContext context;

    public GenericCharacterInitializer(ApplicationContext context) {
        this.context = context;
    }

    @Override
    protected List<BehaviourView> getBehaviourViews() {
        return List.of(
                context.getBean(CharacterLocomotionView.class),
                context.getBean(BehaviourExtensionView.class),
                context.getBean(CharacterDodgeView.class),
                context.getBean(CharacterHitView.class),
                context.getBean(CharacterExternalView.class)
        );
    }

    @Override
    protected ObjectBehaviourBase getController() {
        return context.getBean(GenericCharacterBehaviour.class);
    }
}
