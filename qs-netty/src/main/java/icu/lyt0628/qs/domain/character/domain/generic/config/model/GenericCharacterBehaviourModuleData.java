package icu.lyt0628.qs.domain.character.domain.generic.config.model;

import icu.lyt0628.qs.domain.character.view.support.BehaviourView;

import java.util.Collection;
import java.util.function.Supplier;


public record GenericCharacterBehaviourModuleData(Collection<Supplier<BehaviourView>> behaviourModules) {
}
