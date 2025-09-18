package icu.lyt0628.qs.domain.character.domain.generic.config.builder;

import icu.lyt0628.hierarchyconfigurer.ParentBuilderConfigurerBase;
import icu.lyt0628.qs.domain.character.domain.generic.config.configurer.GenericCharacterBehaviourModuleConfigurerImpl;
import icu.lyt0628.qs.domain.character.domain.generic.config.configurer.GenericCharacterEquipmentConfigurerImpl;
import icu.lyt0628.qs.domain.character.domain.generic.config.configurer.GenericCharacterSkillConfigurerImpl;
import icu.lyt0628.qs.domain.character.domain.generic.config.model.GenericCharacterConfig;

import java.util.HashMap;
import java.util.Map;

public class GenericCharacterConfigBuilderImpl
        extends ParentBuilderConfigurerBase<GenericCharacterConfig,
        GenericCharacterConfigBuilderImpl,
        GenericCharacterConfigBuilder>
        implements
        GenericCharacterConfigBuilder
{
    public Map<Class<?>, Object> sharedObjects = new HashMap<>();

    @Override
    protected GenericCharacterConfig doBuild() {
        var behaviourModuleConfigurer = (GenericCharacterBehaviourModuleConfigurerImpl)sharedObjects.get(GenericCharacterBehaviourModuleConfigurerImpl.class);
        var moduleData = behaviourModuleConfigurer.build();

        var skillConfigurer = (GenericCharacterSkillConfigurerImpl)sharedObjects.get(GenericCharacterSkillConfigurerImpl.class);
        var skillData = skillConfigurer.build();

        var equipmentConfigurer = (GenericCharacterEquipmentConfigurerImpl)sharedObjects.get(GenericCharacterEquipmentConfigurerImpl.class);
        var equipmentData = equipmentConfigurer.build();

        return new GenericCharacterConfig(skillData, equipmentData, moduleData);
    }
}
