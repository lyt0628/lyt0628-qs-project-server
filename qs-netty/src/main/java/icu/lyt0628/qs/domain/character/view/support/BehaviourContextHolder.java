package icu.lyt0628.qs.domain.character.view.support;

import icu.lyt0628.qs.core.world.components.ObjectBehaviourBase;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class BehaviourContextHolder extends ObjectBehaviourBase {
    private BehaviourContext context;
}
