package icu.lyt0628.qs.domain.character.domain.generic.config.builder;


import icu.lyt0628.hierarchyconfigurer.ChildConfigurerBase;
import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.domain.character.domain.generic.config.configurer.*;
import icu.lyt0628.qs.domain.character.domain.generic.config.factory.DefaultGenericCharacterFactory;
import icu.lyt0628.qs.domain.character.domain.generic.config.factory.GenericCharacterFactory;
import reactor.core.publisher.Mono;

public class GenericCharacterBuilderBase
    implements GenericCharacterBuilder{
    GenericCharacterConfigBuilderImpl configBuilder;
    BuilderGenericCharacterConfigurerAdapter adapter;

    public GenericCharacterBuilderBase(){
        configBuilder = new GenericCharacterConfigBuilderImpl();
        adapter = new BuilderGenericCharacterConfigurerAdapter();
    }

    @Override
    public Mono<GameObject> getCharacter(GameObject entity) {
        return getCharacterFactory().getCharacter(entity);
    }

    /// 建造者是有状态的是正常的，但工厂不行
    @Override
    public GenericCharacterFactory getCharacterFactory() {
        configBuilder.apply(adapter);
        return new DefaultGenericCharacterFactory(configBuilder);
    }

    @Override
    public GenericCharacterBehaviourModuleConfigurer configBehaviours() {
        return adapter.moduleConfigurer;
    }

    @Override
    public GenericCharacterSkillConfigurer configSkills() {
        return adapter.skillConfigurer;
    }

    @Override
    public GenericCharacterEquipmentConfigurer configEquipment() {
        return adapter.equipmentConfigurer;
    }

    private static class BuilderGenericCharacterConfigurerAdapter
        extends ChildConfigurerBase<GenericCharacterConfigBuilderImpl,
            GenericCharacterConfigBuilder>
    {
        public final GenericCharacterSkillConfigurerImpl skillConfigurer;
        public GenericCharacterEquipmentConfigurerImpl equipmentConfigurer;
        public GenericCharacterBehaviourModuleConfigurerImpl moduleConfigurer;

        private BuilderGenericCharacterConfigurerAdapter() {
            this.skillConfigurer = new GenericCharacterSkillConfigurerImpl();
            this.equipmentConfigurer = new GenericCharacterEquipmentConfigurerImpl();
            this.moduleConfigurer = new GenericCharacterBehaviourModuleConfigurerImpl();
        }

        @Override
        public void configParent(GenericCharacterConfigBuilderImpl parent) {
            parent.sharedObjects.put(GenericCharacterSkillConfigurerImpl.class, skillConfigurer);
            parent.sharedObjects.put(GenericCharacterEquipmentConfigurerImpl.class, equipmentConfigurer);
            parent.sharedObjects.put(GenericCharacterBehaviourModuleConfigurerImpl.class, moduleConfigurer);
        }
    }
}
