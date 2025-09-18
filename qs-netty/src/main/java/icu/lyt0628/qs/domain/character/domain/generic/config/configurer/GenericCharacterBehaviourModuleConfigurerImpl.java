package icu.lyt0628.qs.domain.character.domain.generic.config.configurer;

import icu.lyt0628.hierarchyconfigurer.ParentBuilderConfigurerBase;
import icu.lyt0628.qs.domain.character.domain.generic.config.model.GenericCharacterBehaviourModuleData;
import icu.lyt0628.qs.domain.character.view.support.BehaviourView;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class GenericCharacterBehaviourModuleConfigurerImpl
    extends ParentBuilderConfigurerBase<GenericCharacterBehaviourModuleData,
        GenericCharacterBehaviourModuleConfigurerImpl,
        GenericCharacterBehaviourModuleConfigurer>
 implements GenericCharacterBehaviourModuleConfigurer{
    private final List<Supplier<BehaviourView>> behaviourModules = new ArrayList<>();

    @Override
    public GenericCharacterBehaviourModuleConfigurer behaviour(Supplier<BehaviourView> behaviourModule) {
        behaviourModules.add(behaviourModule);
        return this;
    }

    @Override
    protected GenericCharacterBehaviourModuleData doBuild() {
        return new GenericCharacterBehaviourModuleData(behaviourModules);
    }
}
