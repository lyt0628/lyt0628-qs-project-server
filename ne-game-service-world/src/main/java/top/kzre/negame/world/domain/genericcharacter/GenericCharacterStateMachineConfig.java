package top.kzre.negame.world.domain.genericcharacter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.config.EnableStateMachineFactory;
import org.springframework.statemachine.config.StateMachineConfigurerAdapter;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;

@Slf4j
@EnableStateMachineFactory
public class GenericCharacterStateMachineConfig
        extends StateMachineConfigurerAdapter<GenericCharacterState, GenericCharacterEvent> {

    @Override
    public void configure(StateMachineStateConfigurer<GenericCharacterState, GenericCharacterEvent> states)
            throws Exception {

        // 链式调用只允许一次 withStates()，否则会覆盖
        states.withStates()
                .initial(GenericCharacterState.LOCOMOTION)
                .state(GenericCharacterState.DEAD);


    }

    @Override
    public void configure(StateMachineTransitionConfigurer<GenericCharacterState, GenericCharacterEvent> transitions) throws Exception {
        transitions.withExternal()
                .source(GenericCharacterState.LOCOMOTION)
                .target(GenericCharacterState.DEAD)
                .event(GenericCharacterEvent.DIE);

    }
}