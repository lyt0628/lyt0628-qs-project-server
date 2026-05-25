package top.kzre.negame.gateway.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.config.EnableStateMachineFactory;
import org.springframework.statemachine.config.StateMachineConfigurerAdapter;
import org.springframework.statemachine.config.builders.StateMachineConfigurationConfigurer;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;
import reactor.core.publisher.Mono;
import top.kzre.negame.gateway.constant.StateMachineActionQualifiers;
import top.kzre.negame.gateway.util.ClientStateMachineLogListener;
import top.kzre.negame.gateway.util.ContinuousActionUtils;

import java.util.EnumSet;
import java.util.function.Function;

/**
 * StateMachine for client connection.
 */
@EnableStateMachineFactory(contextEvents = false)
public class ClientStateMachineConfig
        extends StateMachineConfigurerAdapter<ClientState, ClientEvent> {

    private final ApplicationContext context;
    private final Function<StateContext<ClientState, ClientEvent>, Mono<Void>> enterWorldTransitionAction;
    private final Function<StateContext<ClientState, ClientEvent>, Mono<Void>> exitWorldStateAction;
    public ClientStateMachineConfig(ApplicationContext context,
                                    @Qualifier(StateMachineActionQualifiers.ENTER_WORLD_TRANSITION_ACTION) Function<StateContext<ClientState, ClientEvent>, Mono<Void>> enterWorldTransitionAction,
                                    @Qualifier(StateMachineActionQualifiers.EXIT_WORLD_STATE_ACTION) Function<StateContext<ClientState, ClientEvent>, Mono<Void>> exitWorldStateAction) {
        this.context = context;
        this.enterWorldTransitionAction = enterWorldTransitionAction;
        this.exitWorldStateAction = exitWorldStateAction;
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
//                .stateEntryFunction(ClientState.IN_WORLD, entryWorldStateAction)
                .stateExitFunction(ClientState.IN_WORLD, exitWorldStateAction)
        // 将 enterWorldAction 作为进入 IN_WORLD 状态的进入动作？
        // 实际上应该在 HAS_LOGIN 状态下接收到 TRY_ENTER_WORLD 事件时执行动作，
        // 然后根据动作结果决定是否转移到 IN_WORLD。
        // 这里改为使用内部动作 + 转移守卫或直接由动作负责转移。
        // 为简化，我们使用 HAS_LOGIN 的进入动作？但进入动作会在每次进入 HAS_LOGIN 时执行，不合适。
        // 正确的做法是使用 transitions 中的内部转换（withInternal）或者使用 Action 并手动发送事件。
        // 由于当前是 StateMachineConfigurerAdapter，我们可以在 Transition 中使用 Action，
        // 并在 Action 中根据成功/失败发送 ENTER_WORLD_SUCCESS 或留在当前状态。
        // 但为了代码最小改动，我们将 enterWorldAction 绑定到 TRY_ENTER_WORLD 事件的内部转换上，
        // 并让 enterWorldAction 内部发送 ENTER_WORLD_SUCCESS 事件。
        ;
    }

    @Override
    public void configure(StateMachineTransitionConfigurer<ClientState, ClientEvent> transitions)
            throws Exception {
        transitions
                .withExternal()
                .source(ClientState.DISCONNECTED).target(ClientState.HAS_CONNECTED).event(ClientEvent.HAS_CONNECTED)
                .and()
                .withExternal()
                .source(ClientState.HAS_CONNECTED).target(ClientState.HAS_LOGIN).event(ClientEvent.HAS_LOGIN)
                // 移除 LOADING_WORLD 相关转移，改为内部动作
                .and()
                .withInternal()
                .source(ClientState.HAS_LOGIN).event(ClientEvent.TRY_ENTER_WORLD)
                .actionFunction(enterWorldTransitionAction) // 动作内部根据结果发送 ENTER_WORLD_SUCCESS 或留在当前状态
                .and()
                .withExternal()
                .source(ClientState.HAS_LOGIN).target(ClientState.IN_WORLD).event(ClientEvent.ENTER_WORLD_SUCCESS)
                .and()
                .withExternal()
                .source(ClientState.IN_WORLD).target(ClientState.HAS_LOGIN).event(ClientEvent.TRY_EXIT_WORLD)
                .and()
                .withExternal()
                .source(ClientState.IN_WORLD).target(ClientState.DISCONNECTED).event(ClientEvent.DISCONNECT)
                .and()
                .withExternal()
                .source(ClientState.HAS_LOGIN).target(ClientState.DISCONNECTED).event(ClientEvent.DISCONNECT)
                .and()
                .withExternal()
                .source(ClientState.HAS_LOGIN).target(ClientState.HAS_CONNECTED).event(ClientEvent.LOGOUT);
    }
}