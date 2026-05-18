//package icu.lyt0628.qs.network.handler;
//
//import icu.lyt0628.qs.api.event_ack.GameEventFacadeImpl;
//import icu.lyt0628.qs.api.stream.ClientSubscriptionManager;
//import icu.lyt0628.qs.api.stream.ContextSubscriptionManager;
//import icu.lyt0628.qs.api.stream.GenericSubscriptionManager;
//import top.kzre.negame.config.ClientEvent;
//import top.kzre.negame.config.ClientState;
//import icu.lyt0628.qs.core.ClientManager;
//import icu.lyt0628.qs.core.EntityExtendedStateImpl;
//import icu.lyt0628.qs.core.EntityImpl;
//import icu.lyt0628.qs.core.client.ChannelRequestSenderHolder;
//import icu.lyt0628.qs.core.client.ClientGameEventFacadeHolder;
//import icu.lyt0628.qs.core.client.ClientStateMachineHolder;
//import icu.lyt0628.qs.core.client.MessagerHolder;
//import icu.lyt0628.qs.core.service.ClientLifecycleService;
//import icu.lyt0628.qs.core.util.messager.DefaultMessager;
//import io.netty.channel.ChannelHandler;
//import io.netty.channel.ChannelHandlerContext;
//import io.netty.channel.ChannelInboundHandlerAdapter;
//import org.springframework.statemachine.StateMachine;
//import org.springframework.statemachine.config.StateMachineFactory;
//import org.springframework.stereotype.Component;
//import top.kzre.neframework.core.Entity;
//import top.kzre.neframework.network.*;
//
//import java.util.Optional;
//
//@ChannelHandler.Sharable
//@Component
//public class ClientInitializerHandler extends ChannelInboundHandlerAdapter {
//
//
//    private final StateMachineFactory<ClientState, ClientEvent> stateMachineFactory;
//    private final ClientManager clientManager;
//    private final ContextSubscriptionManager contextSubscriptionRegistry;
//    private final ClientSubscriptionManager clientSubsManager;
//    private final MessageMapperRegistry messageMapperRegistry;
//    private final ClientLifecycleService clientLifecycleService;
//
//    public ClientInitializerHandler(
//            StateMachineFactory<ClientState, ClientEvent> stateMachineFactory,
//            ClientManager clientManager,
//            ContextSubscriptionManager contextSubscriptionRegistry,
//            ClientSubscriptionManager clientSubsManager,
//            MessageMapperRegistry messageMapperRegistry,
//            ClientLifecycleService clientLifecycleService) {
//        this.stateMachineFactory = stateMachineFactory;
//        this.clientManager = clientManager;
//        this.contextSubscriptionRegistry = contextSubscriptionRegistry;
//        this.clientSubsManager = clientSubsManager;
//        this.messageMapperRegistry = messageMapperRegistry;
//        this.clientLifecycleService = clientLifecycleService;
//    }
//
//    @Override
//    public void channelActive(ChannelHandlerContext ctx) throws Exception {
//        String connID = ctx.channel().id().asLongText();
//        // 创建 Session（同时充当旧 Entity 的基础）
//        Session session = new DefaultChannelSession(ctx.channel(), System.nanoTime());
//        ctx.channel().attr(ChannelAttrKeys.SESSION).set(session);
//
//        // 创建旧 Entity（仍保留，用于未迁移的逻辑）
//        StateMachine<ClientState, ClientEvent> clientMachine =
//                stateMachineFactory.getStateMachine("CLIENT_STATE_MACHINE");
//        Entity client = new EntityImpl(connID);
//
//        // 将 Entity 作为 Session 的扩展属性
//        session.attr(SessionAttrKeys.CLIENT).set(client);
//
//        // 组装旧组件到 Entity
//        client.addComponent(new ClientStateMachineHolder(clientMachine));
//        contextSubscriptionRegistry.setRegistry(new GenericSubscriptionManager(ctx));
//        clientSubsManager.setRegistry(new GenericSubscriptionManager(ctx));
//        clientSubsManager.setParent(contextSubscriptionRegistry);
//        client.addComponent(clientSubsManager);
//        GameEventFacadeImpl gameEventFacade = new GameEventFacadeImpl(ctx);
//        client.addComponent(new ClientGameEventFacadeHolder(gameEventFacade));
//        client.addComponent(new MessagerHolder(new DefaultMessager()));
//        client.addComponent(new EntityExtendedStateImpl());
//
//        // 新协议组件：请求发送器，存放于 Session 属性
//        DefaultChannelRequestSender requestSender = new DefaultChannelRequestSender(session, messageMapperRegistry);
//        session.attr(SessionAttrKeys.REQUEST_SENDER).set(requestSender);
//        client.addComponent(new ChannelRequestSenderHolder(requestSender));
//
//        // 注册到全局客户端管理器（保留旧逻辑）
//        clientManager.registerClient(client);
//
//        super.channelActive(ctx);
//    }
//
//    @Override
//    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
//        Session session = ctx.channel().attr(ChannelAttrKeys.SESSION).get();
//        if (session != null) {
//            Optional<Entity> entityOptional = session.attr(SessionAttrKeys.CLIENT).get();
//            entityOptional.ifPresent(entity -> {
//                clientLifecycleService.quitGame(entity).subscribe();
//                ctx.channel().attr(ChannelAttrKeys.SESSION).set(null);
//            });
//
//        }
//        super.channelInactive(ctx);
//    }
//
//    public static Session getSession(ChannelHandlerContext ctx) {
//        return ctx.channel().attr(ChannelAttrKeys.SESSION).get();
//    }
//}