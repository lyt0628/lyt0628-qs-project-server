package icu.lyt0628.qs.domain.character.domain.generic.config.builder;

import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.domain.character.domain.generic.config.configurer.GenericCharacterBehaviourModuleConfigurer;
import icu.lyt0628.qs.domain.character.domain.generic.config.configurer.GenericCharacterEquipmentConfigurer;
import icu.lyt0628.qs.domain.character.domain.generic.config.configurer.GenericCharacterSkillConfigurer;
import icu.lyt0628.qs.domain.character.domain.generic.config.factory.GenericCharacterFactory;
import reactor.core.publisher.Mono;

public interface GenericCharacterBuilder {
    /**
     * 对于客户端，组件是环境级别的东西。
     * 但对于服务端，组件是自己管理的状态，建造者不应该影响状态
     * 所以这个实体必须外部提供
     */
    Mono<GameObject> getCharacter(GameObject entity);
    GenericCharacterFactory getCharacterFactory();
    GenericCharacterBehaviourModuleConfigurer configBehaviours();
    GenericCharacterSkillConfigurer configSkills();
    GenericCharacterEquipmentConfigurer configEquipment();
}
