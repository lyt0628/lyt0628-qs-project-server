package icu.lyt0628.qs.domain.character.domain.generic.config.factory;


import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.core.world.components.ObjectBehaviour;
import icu.lyt0628.qs.domain.character.domain.generic.*;
import icu.lyt0628.qs.domain.character.domain.generic.config.builder.GenericCharacterConfigBuilderImpl;
import icu.lyt0628.qs.domain.character.domain.generic.config.model.GenericCharacterConfig;
import icu.lyt0628.qs.domain.character.view.generic.GenericCharacterViewFacadeBehaviour;
import icu.lyt0628.qs.domain.character.view.support.BehaviourView;
import icu.lyt0628.qs.domain.character.view.support.CharacterStateMachineHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.config.StateMachineBuilder;
import reactor.core.publisher.Mono;

import java.util.function.Supplier;

@Slf4j
public class GenericCharacterFactoryBase implements GenericCharacterFactory{
    private final GenericCharacterConfigBuilderImpl configBuilder;
    private GenericCharacterConfig config;

    protected GenericCharacterConfig getConfig(){
        if(config == null){
            // 因为 builder 是有状态的 所以必须缓存第一次构建的结果
            // 防止重复构建破坏状态
            config = configBuilder.build();
        }
        return config;
    }

    public GenericCharacterFactoryBase(GenericCharacterConfigBuilderImpl configBuilder) {
        this.configBuilder = configBuilder;
    }

    @Override
    public Mono<GameObject> getCharacter(GameObject gameObject) {

        return Mono.defer(()->{
            var cfg = getConfig();
            var equipmentData = cfg.equipmentData();
            var behaviourModules = cfg.behaviourModules();

            var behaviourSuppers = behaviourModules.behaviourModules();

            var behaviours = new java.util.ArrayList<>(behaviourSuppers.stream().map(Supplier::get).toList());
            for (BehaviourView behaviour : behaviours) {
                if(behaviour instanceof  ObjectBehaviour behaviourComp){
                    gameObject.addComponent(behaviourComp);
                }
            }



            // 构建角色模型
            var model = new GenericCharacterModelImpl(null, null, null);
            GenericCharacterModelHolder modelHolder = new GenericCharacterModelHolder(model);
            gameObject.addComponent(modelHolder);

            var equipment = new GenericCharacterEquipmentImpl();
            model.setEquipment(equipment);
            var skills = new GenericCharacterMagicImpl();
            model.setMagic(skills);



            // 因为组件由外部提供，所以我们就不收集作为原先组件的行为模组了

            // 应用行为模组构建
            StateMachineBuilder.Builder<String, String> stateMachineBuilder = new StateMachineBuilder.Builder<>();
            CharacterCreationContext buildCharacterContext = new CharacterCreationContextImpl(stateMachineBuilder);
            behaviours.forEach(b-> {
                try {
                    b.onBuildCharacter(buildCharacterContext);
                } catch (Exception e) {
                    log.error(e.getMessage());
                    throw new RuntimeException(e);
                }
            });
            // 构建角色
            var stateMachine = stateMachineBuilder.build();
            ///  添加约定组件
            gameObject.addComponent(new CharacterStateMachineHolder(stateMachine));


            // 初始化行为模组
            var initializationContext = new CharacterInitializationContextImpl(stateMachine);
            behaviours.forEach(b-> {
                try {
                    b.onCharacterInitialized(initializationContext);
                } catch (Exception e) {
                    log.error(e.getMessage());
                    throw new RuntimeException(e);
                }
            });

            /// ////////////////////////////////////// 基础设施构建好了之后，再来装配领域构件


            // Equipments
            Mono<Object> weaponMono = Mono.defer(() -> {
                var weaponSupplier = equipmentData.weapon();
                if (weaponSupplier != null) {
                    return weaponSupplier.apply(gameObject)
                            .doOnNext(equipment::setWeapon);
                }
                return Mono.empty();
            });

            var viewFacade = new GenericCharacterViewFacadeBehaviour();
            gameObject.addComponent(viewFacade);

            var controller = new GenericCharacterControllerImpl(model, viewFacade);
            var controllerHolder = new GenericCharacterControllerHolder(controller);
            gameObject.addComponent(controllerHolder);


            /// 构建外就启动角色
            return weaponMono
                    .then(stateMachine.startReactively())
                    .then(Mono.just(gameObject));
        });
    }
}
