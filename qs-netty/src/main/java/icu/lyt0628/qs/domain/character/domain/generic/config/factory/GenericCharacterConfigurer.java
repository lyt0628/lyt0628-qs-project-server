package icu.lyt0628.qs.domain.character.domain.generic.config.factory;

import icu.lyt0628.qs.domain.character.domain.generic.config.configurer.GenericCharacterBehaviourModuleConfigurer;
import icu.lyt0628.qs.domain.character.domain.generic.config.configurer.GenericCharacterEquipmentConfigurer;
import icu.lyt0628.qs.domain.character.domain.generic.config.configurer.GenericCharacterSkillConfigurer;

public interface GenericCharacterConfigurer {
    void configEquipment(GenericCharacterEquipmentConfigurer equipment);
    void configSkills(GenericCharacterSkillConfigurer skills);
    void configBehaviourModules(GenericCharacterBehaviourModuleConfigurer behaviourModules);

}
