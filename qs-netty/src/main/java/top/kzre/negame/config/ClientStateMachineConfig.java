package top.kzre.negame.config;


import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.config.EnableStateMachineFactory;
import org.springframework.statemachine.config.StateMachineConfigurerAdapter;
import org.springframework.statemachine.config.builders.StateMachineConfigurationConfigurer;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;
import org.springframework.statemachine.listener.StateMachineListener;
import org.springframework.statemachine.listener.StateMachineListenerAdapter;
import org.springframework.statemachine.state.State;
import reactor.core.publisher.Mono;
import top.kzre.negame.util.ClientStateMachineLogListener;

import java.util.EnumSet;
import java.util.function.Function;

/**
 * StateMachine for client connection.
 */
@EnableStateMachineFactory(contextEvents = false)
public class ClientStateMachineConfig
                    extends StateMachineConfigurerAdapter<ClientState, ClientEvent> {

    private final ApplicationContext context;
    private final Function<StateContext<ClientState, ClientEvent>, Mono<Void>> enterWorldAction;
    public ClientStateMachineConfig(ApplicationContext context,
                                    @Qualifier("enterWorldAction") Function<StateContext<ClientState, ClientEvent>, Mono<Void>> enterWorldAction) {
        this.context = context;
        this.enterWorldAction = enterWorldAction;
    }

    @Override
    public void configure(StateMachineConfigurationConfigurer<ClientState, ClientEvent> config)
            throws Exception {

        config
            .withConfiguration()
            .beanFactory(context)
            .autoStartup(true)
            .listener(new ClientStateMachineLogListener());
    }

    @Override
    public void configure(StateMachineStateConfigurer<ClientState, ClientEvent> states)
            throws Exception {

        states
            .withStates()
            .initial(ClientState.DISCONNECTED)
            .states(EnumSet.allOf(ClientState.class))
                .stateEntryFunction(ClientState.LOADING_WORLD, enterWorldAction);
    }

    @Override
    public void configure(StateMachineTransitionConfigurer<ClientState, ClientEvent> transitions)
            throws Exception {

//        Mono
        transitions
            // 基本状态转移，离线->连接->登录->大世界->离线
            .withExternal()
                .source(ClientState.DISCONNECTED).target(ClientState.HAS_CONNECTED).event(ClientEvent.HAS_CONNECTED)
                .and()
                .withExternal()
                .source(ClientState.HAS_CONNECTED).target(ClientState.HAS_LOGIN).event(ClientEvent.HAS_LOGIN)
                .and()
                .withExternal()
                .source(ClientState.HAS_LOGIN).target(ClientState.LOADING_WORLD).event(ClientEvent.TRY_ENTER_WORLD)

                .and()
                .withExternal()
                .source(ClientState.LOADING_WORLD).target(ClientState.IN_WORLD).event(ClientEvent.ENTER_WORLD_SUCCESS)
                .and()
                .withExternal()
                .source(ClientState.IN_WORLD).target(ClientState.HAS_LOGIN).event(ClientEvent.TRY_EXIT_WORLD)
                .and()
                .withExternal()
                .source(ClientState.HAS_LOGIN).target(ClientState.DISCONNECTED).event(ClientEvent.DISCONNECT)

                 //玩家登出
                .and()
                .withExternal()
                .source(ClientState.HAS_LOGIN).target(ClientState.HAS_CONNECTED).event(ClientEvent.LOGOUT);

    }



}
