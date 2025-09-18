package icu.lyt0628.qs.client.util;


import icu.lyt0628.qs.common.ecs.ComponentBase;
import icu.lyt0628.qs.config.ClientEvent;
import icu.lyt0628.qs.config.ClientState;
import icu.lyt0628.qs.constant.Constants;
import lombok.Getter;
import org.springframework.statemachine.StateMachine;

/**
 * 客户端连接必须组件，为客户端维护一个状态机
 */
@Getter
public class ClientStateMachineHolder extends ComponentBase {
    private final StateMachine<ClientState, ClientEvent> stateMachine;

    public ClientStateMachineHolder(StateMachine<ClientState, ClientEvent> stateMachine){
        this.stateMachine = stateMachine;
    }

    @Override
    public void onStart() {
        stateMachine.getExtendedState().getVariables()            .put(Constants.CLIENT_STATE_MACHINE_EXTENDED_CONTEXT_CLIENT_ENTRY, getEntity());

    }
}
