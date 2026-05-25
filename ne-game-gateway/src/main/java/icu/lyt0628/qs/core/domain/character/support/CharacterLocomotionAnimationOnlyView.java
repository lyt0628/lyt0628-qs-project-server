package icu.lyt0628.qs.core.domain.character.support;

import icu.lyt0628.qs.core.domain.character.CharacterCreationContext;
import icu.lyt0628.qs.core.domain.character.CharacterInitializationContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * TODO 服务器动画实现后，再回过头了完成这个
 */
@Slf4j
@Component
@Scope("prototype")
public class CharacterLocomotionAnimationOnlyView implements BehaviourView {
    @Override
    public void onBuildCharacter(CharacterCreationContext ctx) throws Exception {

    }

    @Override
    public void onCharacterInitialized(CharacterInitializationContext context) {

    }
}
