package icu.lyt0628.qs.config;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.statemachine.config.EnableStateMachineFactory;
import org.springframework.statemachine.config.StateMachineConfigurerAdapter;
import org.springframework.statemachine.config.builders.StateMachineConfigurationConfigurer;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;
import org.springframework.statemachine.listener.StateMachineListener;
import org.springframework.statemachine.listener.StateMachineListenerAdapter;
import org.springframework.statemachine.state.State;

import java.util.EnumSet;

/**
 * StateMachine for client connection.
 */
@EnableStateMachineFactory(contextEvents = false)
public class ClientStateMachineConfig
                    extends StateMachineConfigurerAdapter<ClientState, ClientEvent> {

    @Autowired
    ApplicationContext context;

    @Override
    public void configure(StateMachineConfigurationConfigurer<ClientState, ClientEvent> config)
            throws Exception {
        config
            .withConfiguration()
            .beanFactory(context)
            .autoStartup(true)
            .listener(listener());
    }

    @Override
    public void configure(StateMachineStateConfigurer<ClientState, ClientEvent> states)
            throws Exception {
        states
            .withStates()
            .initial(ClientState.Disconnected)
            .states(EnumSet.allOf(ClientState.class))
                .state(ClientState.HasLogin,
                        // 进入大世界成功事件延迟到Loading状态处理，因为是在监听器中完成的状态转移
                        ClientEvent.EnterWorldSuccess);

    }


    @Override
    public void configure(StateMachineTransitionConfigurer<ClientState, ClientEvent> transitions)
            throws Exception {
//        Mono
        transitions
            // 基本状态转移，离线->连接->登录->大世界->离线
            .withExternal()
                .source(ClientState.Disconnected).target(ClientState.HasConnected).event(ClientEvent.Connect)
                .and()
                .withExternal()
                .source(ClientState.HasConnected).target(ClientState.HasLogin).event(ClientEvent.Login)
                .and()
                .withExternal()
                .source(ClientState.HasLogin).target(ClientState.Loading).event(ClientEvent.TryEnterWorld)
                .and()
                .withExternal()
                .source(ClientState.Loading).target(ClientState.InWorld).event(ClientEvent.EnterWorldSuccess)
                .and()
                .withExternal()
                .source(ClientState.InWorld).target(ClientState.HasLogin).event(ClientEvent.ExitWorld)
                .and()
                .withExternal()
                .source(ClientState.HasLogin).target(ClientState.Disconnected).event(ClientEvent.Disconnect)

                 //玩家登出
                .and()
                .withExternal()
                .source(ClientState.HasLogin).target(ClientState.HasConnected).event(ClientEvent.Logout);

    }


    @Bean
    public StateMachineListener<ClientState, ClientEvent> listener() {
        return new StateMachineListenerAdapter<ClientState, ClientEvent>() {
            @Override
            public void stateChanged(State<ClientState, ClientEvent> from, State<ClientState, ClientEvent> to) {
                System.out.println("State change to " + to.getId());
            }
        };
    }
}
