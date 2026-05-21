package top.kzre.negame.gateway.auth.handler;

import com.google.protobuf.InvalidProtocolBufferException;

import icu.lyt0628.qs.core.ClientManager;
import icu.lyt0628.qs.core.EntityImpl;
import top.kzre.negame.gateway.auth.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.StateMachineFactory;
import reactor.core.publisher.Mono;


import top.kzre.neframework.common.util.Attribute;

import top.kzre.neframework.core.Entity;
import top.kzre.neframework.envelope.*;
import top.kzre.neframework.envelope.spring.annotation.EnvelopeHandler;

import top.kzre.negame.gateway.config.ClientEvent;
import top.kzre.negame.gateway.config.ClientState;
import top.kzre.negame.constant.SessionAttrKeys;
import top.kzre.negame.messages.MessageType;
import top.kzre.negame.messages.msg.auth.v1.LoginRequest;
import top.kzre.negame.messages.msg.auth.v1.LoginResponse;
import top.kzre.negame.gateway.util.ConnectionHolder;
import top.kzre.negame.gateway.util.GameStateMachineHolder;

import top.kzre.negame.gateway.util.RequestSenderHolder;
import top.kzre.negame.gateway.util.SessionHolder;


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
        EntityImpl entity = new EntityImpl(UUID.randomUUID().toString());
//        entity.start();
        clientManager.registerClient(entity);
        session.removeCloseListener(this::onSessionClose);
        session.addCloseListener(this::onSessionClose);
        attr.set(entity);
        StateMachine<ClientState, ClientEvent> sm = stateMachineFactory.getStateMachine();
        sm.startReactively().subscribe();
        sm.sendEvent(Mono.just(MessageBuilder.withPayload(ClientEvent.HAS_CONNECTED).build())).subscribe();
        entity.addComponent(new SessionHolder(session));
        entity.addComponent(new GameStateMachineHolder(sm));
        entity.addComponent(new ConnectionHolder(session.getChannelCtx()));
        entity.addComponent(new RequestSenderHolder(session.createRegisteredSender(requestRegistry)));
        return authService.login(entity, request.getUsername(), request.getPassword())
                .then(Mono.just(LoginResponse.newBuilder()
                        .setSuccess(true)
                        .build()));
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
        opt.ifPresent(clientManager::unregisterClient);
    }
}