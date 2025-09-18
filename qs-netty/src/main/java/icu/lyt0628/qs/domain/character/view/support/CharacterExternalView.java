package icu.lyt0628.qs.domain.character.view.support;

import icu.lyt0628.qs.domain.character.domain.generic.config.factory.CharacterCreationContext;
import icu.lyt0628.qs.domain.character.domain.generic.config.factory.CharacterInitializationContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Scope;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.StateMachineBuilder;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@Scope("prototype")
public class CharacterExternalView implements BehaviourView{
    public static final String STATE_EXTERNAL = "STATE_EXTERNAL";
    public static final String EVENT_EXTERNAL_ENTER = "EVENT_EXTERNAL_ENTER";
    public static final String EVENT_EXTERNAL_EXIT = "EVENT_EXTERNAL_EXIT";

    private StateMachine<String, String> stateMachine;

    public void beginControl(){
        if(stateMachine != null){
            stateMachine.sendEvent(Mono.just(MessageBuilder
                    .withPayload(EVENT_EXTERNAL_ENTER).build())).subscribe();
        }
    }

    public void endControl(){
        if(stateMachine != null){
            stateMachine.sendEvent(Mono.just(MessageBuilder
                    .withPayload(EVENT_EXTERNAL_EXIT).build())).subscribe();
        }
    }

    @Override
    public void onBuildCharacter(CharacterCreationContext ctx) throws Exception {
        StateMachineBuilder.Builder<String, String> stateMachineBuilder = ctx.getStateMachineBuilder();

        stateMachineBuilder.configureStates()
                .withStates().state(STATE_EXTERNAL);

        // 外部控制与其他视图状态的转移
        stateMachineBuilder.configureTransitions()
                .withExternal()
                .source(CharacterLocomotionView.STATE_LOCOMOTION).target(STATE_EXTERNAL).event(EVENT_EXTERNAL_ENTER)
                .and().withExternal()
                .source(STATE_EXTERNAL).target(CharacterLocomotionView.STATE_LOCOMOTION).event(EVENT_EXTERNAL_EXIT);
    }

    @Override
    public void onCharacterInitialized(CharacterInitializationContext context) {
        stateMachine = context.getStateMachine();
    }
}
