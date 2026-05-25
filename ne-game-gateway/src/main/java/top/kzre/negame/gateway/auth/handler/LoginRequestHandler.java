package top.kzre.negame.gateway.auth.handler;

import com.google.protobuf.InvalidProtocolBufferException;
import icu.lyt0628.qs.core.ClientManager;
import icu.lyt0628.qs.core.EntityImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.StateMachineEventResult;
import org.springframework.statemachine.config.StateMachineFactory;
import reactor.core.publisher.Mono;
import top.kzre.neframework.common.util.Attribute;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.envelope.*;
import top.kzre.neframework.envelope.spring.annotation.EnvelopeHandler;
import top.kzre.negame.constant.GameStateMachineExtendedStateKeys;
import top.kzre.negame.constant.SessionAttrKeys;
import top.kzre.negame.gateway.auth.service.AuthService;
import top.kzre.negame.gateway.config.ClientEvent;
import top.kzre.negame.gateway.config.ClientState;
import top.kzre.negame.gateway.util.ConnectionHolder;
import top.kzre.negame.gateway.util.GameStateMachineHolder;
import top.kzre.negame.gateway.util.RequestSenderHolder;
import top.kzre.negame.gateway.util.SessionHolder;
import top.kzre.negame.messages.MessageType;
import top.kzre.negame.messages.msg.auth.v1.LoginRequest;
import top.kzre.negame.messages.msg.auth.v1.LoginResponse;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@EnvelopeHandler(messageType = MessageType.CS_LOGIN, mapperClass = LoginRequestHandler.MessageMapper.class)
public class LoginRequestHandler implements IServerRequestHandler<LoginRequest, LoginResponse> {
    private final InternalRequestRegistry requestRegistry;
    private final AuthService authService;
    private final StateMachineFactory<ClientState, ClientEvent> stateMachineFactory;
    private final ClientManager clientManager;
    public LoginRequestHandler(InternalRequestRegistry requestRegistry, AuthService authService, StateMachineFactory<ClientState, ClientEvent> stateMachineFactory, ClientManager clientManager) {
        this.requestRegistry = requestRegistry;
        this.authService = authService;
        this.stateMachineFactory = stateMachineFactory;
        this.clientManager = clientManager;
    }

    @Override
    public Mono<LoginResponse> handle(LoginRequest request, RequestContext context) {

        Session session = context.getSession();
        Attribute<Entity> attr = session.attr(SessionAttrKeys.CLIENT);

        // 1. 如果当前 Session 已经关联了 Entity，直接复用，避免重复创建
        Optional<Entity> existingEntity = attr.get();
        if (existingEntity.isPresent()) {
            log.info("Client entity already exists for session, reusing. entityId={}", existingEntity.get().getId());
            return authService.login(existingEntity.get(), request.getUsername(), request.getPassword())
                    .then(Mono.just(LoginResponse.newBuilder().setSuccess(true).build()));
        }

        // 2. 首次连接：创建新 Entity 并初始化所有组件
        EntityImpl entity = new EntityImpl(UUID.randomUUID().toString());
        clientManager.registerClient(entity);

        session.removeCloseListener(this::onSessionClose);
        session.addCloseListener(this::onSessionClose);

        attr.set(entity);

        StateMachine<ClientState, ClientEvent> sm = stateMachineFactory.getStateMachine();
        sm.getExtendedState().getVariables().put(GameStateMachineExtendedStateKeys.CLIENT, entity);
        sm.sendEvent(Mono.just(MessageBuilder.withPayload(ClientEvent.HAS_CONNECTED).build())).subscribe();

        entity.addComponent(new SessionHolder(session));
        entity.addComponent(new GameStateMachineHolder(sm));
        entity.addComponent(new ConnectionHolder(session.getChannelCtx()));
        entity.addComponent(new RequestSenderHolder(session.createRegisteredSender(requestRegistry)));

        return authService.login(entity, request.getUsername(), request.getPassword())
                .then(Mono.just(LoginResponse.newBuilder().setSuccess(true).build()));
    }


    public static class MessageMapper implements IMessageMapper<LoginResponse, LoginRequest> {

        @Override
        public byte[] serializeOutMessage(LoginResponse message) {
            return message.toByteArray();
        }

        @Override
        public LoginRequest deserializeInMessage(byte[] body) {
            try {
                return LoginRequest.parseFrom(body);
            } catch (InvalidProtocolBufferException e) {
                throw new RuntimeException("Failed to parse LoginRequest", e);
            }
        }
    }

    /**
     * 清理连接资源
     */
    private void onSessionClose(ISession session){
        log.info("session closed.");
        Optional<Entity> opt = session.attr(SessionAttrKeys.CLIENT).get();
        opt.ifPresentOrElse(client -> {
            client.findComponent(GameStateMachineHolder.class)
                            .ifPresentOrElse(holder->{
                                StateMachine<ClientState, ClientEvent> sm = holder.getStateMachine();
                                if(sm != null){
                                    sm.sendEvent(Mono.just(MessageBuilder
                                            .withPayload(ClientEvent.DISCONNECT).build()))
                                            .subscribe(
                                                    x->{
                                                        // 处理成功直接注销
                                                        if (x.getResultType() != StateMachineEventResult.ResultType.ACCEPTED) {
                                                            log.warn("disconnect message failed.");
                                                        }else {
                                                            log.info("disconnect message{}", x.getResultType());
                                                        }
                                                        // 不管有没有处理成功都要取消注册
                                                        clientManager.unregisterClient(client);
                                                    }
                                            );
                                }else {
                                    log.warn("state machine absent.");
                                    clientManager.unregisterClient(client);
                                }
                            },()->{ // 状态机不存在，直接取消注册
                                log.warn("state machine holder absent.");
                                clientManager.unregisterClient(client);
                            });

        },()->{
            log.warn("client absent when session closed.");
        });
    }
}