package icu.lyt0628.qs.domain.character.domain.generic.config.configurer;

import icu.lyt0628.qs.domain.character.view.support.BehaviourView;

import java.util.function.Supplier;

public interface GenericCharacterBehaviourModuleConfigurer {
    GenericCharacterBehaviourModuleConfigurer behaviour(Supplier<BehaviourView> behaviourModule);
}
