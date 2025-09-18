package icu.lyt0628.qs;

import icu.lyt0628.qs.api.event_ack.GameEventFacadeImpl;
import icu.lyt0628.qs.api.stream.ClientSubscriptionManager;
import icu.lyt0628.qs.api.stream.ContextSubscriptionManager;
import icu.lyt0628.qs.api.stream.GenericSubscriptionManager;
import icu.lyt0628.qs.api.stream.SubscriptionManager;
import icu.lyt0628.qs.client.util.ClientGameEventFacadeHolder;
import icu.lyt0628.qs.client.util.ClientStateMachineHolder;
import icu.lyt0628.qs.client.util.MessagerHolder;
import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.common.ecs.EntityImpl;
import icu.lyt0628.qs.config.ClientEvent;
import icu.lyt0628.qs.config.ClientState;
import icu.lyt0628.qs.constant.Constants;
import icu.lyt0628.qs.global.ClientManager;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.ReqType;
import icu.lyt0628.qs.system.ClientLifecycleSystem;
import icu.lyt0628.qs.util.messager.DefaultMessager;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Scope;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * 所有的客户端连接都共用这一个 Dispatcher， 客户端的辨别 不应该依赖于 EventLoop 线程
 * 而应该依赖于业务标识
 */
@Slf4j
@Component
@Scope("prototype") // 每个连接独立一个订阅转发器
public class StreamMessageHandler
        extends ChannelInboundHandlerAdapter
        implements BeanPostProcessor {
    private final ClientLifecycleSystem clientLifecycleSystem;
    private final StateMachineFactory<ClientState, ClientEvent> clientStateMachineFactory;

    private final ClientManager clientManager;
    private final ContextSubscriptionManager contextSubscriptionRegistry;
    private final ClientSubscriptionManager clientSubsManager;
    GameEventFacadeImpl gameEventFacade;

    public StreamMessageHandler(ClientLifecycleSystem clientLifecycleSystem, StateMachineFactory<ClientState, ClientEvent> clientStateMachineFactory, ClientManager clientManager, ContextSubscriptionManager contextSubscriptionRegistry, ClientSubscriptionManager clientSubsManager) {
        this.clientLifecycleSystem = clientLifecycleSystem;
        this.clientStateMachineFactory = clientStateMachineFactory;
        this.clientManager = clientManager;
        this.contextSubscriptionRegistry = contextSubscriptionRegistry;
        this.clientSubsManager = clientSubsManager;
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        // Create statemachine to trace new client.
        var connID = ctx.channel().id().asLongText();
        // TODO 服务器用状态机好像没什么用，因为大部分动作都是异步的
        var clientMachine = clientStateMachineFactory
            .getStateMachine(Constants.CLIENT_STATE_MACHINE_NAME);

        /// 客户端 实体
        var client = new EntityImpl(connID);
        var clientStateMachine = new ClientStateMachineHolder(clientMachine);

        // 订阅管理
        contextSubscriptionRegistry.setRegistry(new GenericSubscriptionManager(ctx));
        clientSubsManager.setRegistry(new GenericSubscriptionManager(ctx));
        clientSubsManager.setParent(contextSubscriptionRegistry);

        client.addComponent(clientStateMachine);
        client.addComponent(clientSubsManager);

        // SC 方向的请求响应
        gameEventFacade = new GameEventFacadeImpl(ctx);
        ClientGameEventFacadeHolder clientGameEventFacadeHolder = new ClientGameEventFacadeHolder(gameEventFacade);
        client.addComponent(clientGameEventFacadeHolder);

        // 连接范围的消息订阅，作为事件总线
        MessagerHolder messagerHolder = new MessagerHolder(new DefaultMessager());
        client.addComponent(messagerHolder);

        clientManager.registerClient(client);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
//        super.channelInactive(ctx); // 不用传给下一个处理器了
        // TODO: 处理玩家断线，释放资源，防止内存泄漏
        // 把所有的实体stop
        var connID = ctx.channel().id().asLongText();
        Entity client = clientManager.get(connID);
        clientLifecycleSystem.quitGame(client).subscribe();
    }

    @Override
    public void channelRead(ChannelHandlerContext context, Object msg)
    {
        GameReq gameReq = (GameReq) msg;
        ReqType type = gameReq.getHeader().getType();

        if(type == ReqType.REQ_TYPE_STREAM){
            handleStream(context, gameReq);
        }
        else if(type == ReqType.REQ_TYPE_RESP){
            handleResponse(gameReq);
        }else {
            context.fireChannelRead(msg);
        }

    }

    private void handleResponse(GameReq gameReq) {
        gameEventFacade.onResponseMessage(gameReq);
    }

    private void handleStream(ChannelHandlerContext context, GameReq gameReq) {
        // 根据消息工作模式分发api, 转发到另外一个系统实现 对象，去看一下netty-http 的实现
        // 不要暴露 connection，要不用户可能直接传消息了，不好
        Mono.justOrEmpty(gameReq)
                .flatMap(req ->
                        clientManager.getReactively(context.channel().id().asLongText())
                                .map(cli -> cli.getComponent(SubscriptionManager.class))
                                .flatMap(subsManager -> subsManager
                                        .getSubscriptionReactively(req.getHeader().getPath())
                                        .doOnNext(subs->{
                                            log.debug("Client Msg reached");
                                            subs.getReqSink().tryEmitNext(req);
                                            // 如果 end_of_stream 为 true， 就直接清除流
                                           if(req.getHeader().getEndOfStream()) {
                                               subsManager.completeRequest(subs);
                                           }
                                        }))
                )
                .subscribe();
    }


}
