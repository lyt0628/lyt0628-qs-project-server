package icu.lyt0628.qs.core.domain.agent.controller;

import org.springframework.statemachine.config.EnableStateMachineFactory;
import org.springframework.statemachine.config.StateMachineConfigurerAdapter;


@EnableStateMachineFactory(name = "samuraiAgentStateMachineFactory", contextEvents = false)
public class SamuraiAgentStateMachineConfig
        extends StateMachineConfigurerAdapter<SamuraiAgentState, SamuraiAgentEvent> {

}
