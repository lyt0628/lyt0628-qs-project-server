package top.kzre.negame.auth.requesthandler;

import com.google.protobuf.InvalidProtocolBufferException;

import icu.lyt0628.qs.core.ClientManager;
import icu.lyt0628.qs.core.EntityImpl;
import icu.lyt0628.qs.core.service.ClientLifecycleService;
import icu.lyt0628.qs.core.service.ClientLifecycleServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;


import top.kzre.neframework.common.util.Attribute;

import top.kzre.neframework.core.Entity;
import top.kzre.neframework.envelope.*;
import top.kzre.neframework.envelope.spring.annotation.EnvelopeHandler;

import top.kzre.negame.auth.AuthService;
import top.kzre.negame.auth.model.LoginData;
import top.kzre.negame.config.ClientEvent;
import top.kzre.negame.config.ClientState;
import top.kzre.negame.constant.SessionAttrKeys;
import top.kzre.negame.messages.MessageType;
import top.kzre.negame.messages.msg.auth.v1.LoginRequest;
import top.kzre.negame.messages.msg.auth.v1.LoginResponse;
import top.kzre.negame.util.ConnectionHolder;
import top.kzre.negame.util.GameStateMachineHolder;

import top.kzre.negame.util.RequestSenderHolder;
import top.kzre.negame.util.SessionHolder;


import java.util.Optional;
import java.util.UUID;

@Slf4j
@EnvelopeHandler(messageType = MessageType.CS_LOGIN, mapperClass = LoginRequestHandler.MessageMapper.class)
public class LoginRequestHandler implements IServerRequestHandler<LoginRequest, LoginResponse> {
    private final InternalRequestRegistry requestRegistry;
    private final ClientLifecycleService clientLifecycleService;
    private final StateMachineFactory<ClientState, ClientEvent> stateMachineFactory;
    private final ClientManager clientManager;
    public LoginRequestHandler(InternalRequestRegistry requestRegistry, ClientLifecycleService clientLifecycleService, StateMachineFactory<ClientState, ClientEvent> stateMachineFactory, ClientManager clientManager) {
        this.requestRegistry = requestRegistry;
        this.clientLifecycleService = clientLifecycleService;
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
        return clientLifecycleService.login(entity, request.getUsername(), request.getPassword())
                .then(Mono.just(LoginResponse.newBuilder()
                        .setSuccess(true)
                        .build()));
    }

    @Component
    public static class MessageMapper implements IMessageMapper<LoginResponse, LoginRequest> {

        @Override
        public byte[] serializeOutMessage(LoginResponse data) {
            return data.toByteArray();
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