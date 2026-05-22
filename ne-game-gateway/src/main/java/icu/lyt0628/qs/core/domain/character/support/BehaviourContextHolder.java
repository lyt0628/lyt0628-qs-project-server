package icu.lyt0628.qs.core.domain.character.support;

import lombok.Getter;
import lombok.Setter;
import top.kzre.neframework.engine.ObjectBehaviourBase;

@Setter
@Getter
public class BehaviourContextHolder extends ObjectBehaviourBase {
    private BehaviourContext context;
}
