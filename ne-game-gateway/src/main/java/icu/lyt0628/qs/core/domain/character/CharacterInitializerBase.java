package icu.lyt0628.qs.core.domain.character;

import icu.lyt0628.qs.core.domain.character.support.BehaviourView;
import icu.lyt0628.qs.core.domain.character.support.CharacterStateMachineHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.config.StateMachineBuilder;
import reactor.core.publisher.Mono;
import top.kzre.neframework.engine.GameObject;
import top.kzre.neframework.engine.ObjectBehaviour;
import top.kzre.neframework.engine.ObjectBehaviourBase;

import java.util.List;

@Slf4j
public abstract class CharacterInitializerBase implements CharacterInitializer {

    protected abstract List<BehaviourView> getBehaviourViews();

    protected abstract ObjectBehaviourBase getController();


    @Override
    public Mono<Void> initialize(GameObject go) {
        return Mono.defer(() -> {
            var behaviours = getBehaviourViews();
            for (BehaviourView behaviour : behaviours) {
                if (behaviour instanceof ObjectBehaviour b) {
                    go.addComponent(b);
                }
            }

            // 应用行为模组构建
            StateMachineBuilder.Builder<String, String> stateMachineBuilder = new StateMachineBuilder.Builder<>();
            CharacterCreationContext buildCharacterContext = new CharacterCreationContextImpl(stateMachineBuilder);
            behaviours.forEach(b -> {
                try {
                    b.onBuildCharacter(buildCharacterContext);
                } catch (Exception e) {
                    log.error(e.getMessage());
                    throw new RuntimeException(e);
                }
            });

            // 构建角色
            var stateMachine = stateMachineBuilder.build();
            go.addComponent(new CharacterStateMachineHolder(stateMachine));

            var initializationContext = new CharacterInitializationContextImpl(stateMachine);
            behaviours.forEach(b -> {
                try {
                    b.onCharacterInitialized(initializationContext);
                } catch (Exception e) {
                    log.error(e.getMessage());
                    throw new RuntimeException(e);
                }
            });

            go.addComponent(getController());

            return stateMachine.startReactively();
        });
    }
}
