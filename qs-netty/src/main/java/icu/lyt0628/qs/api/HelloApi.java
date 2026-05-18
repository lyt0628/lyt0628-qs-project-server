//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.builder.HelloACKSubscriptionBuilder;
//import icu.lyt0628.qs.api.builder.HelloSubscriptionBuilder;
//import icu.lyt0628.qs.api.stream.StreamSubscription;
//import top.kzre.negame.config.ClientEvent;
//import icu.lyt0628.qs.constant.MessagePaths;
//import icu.lyt0628.qs.core.ClientManager;
//import icu.lyt0628.qs.core.client.ClientStateMachineHolder;
//import icu.lyt0628.qs.core.service.ClientLifecycleService;
//import icu.lyt0628.qs.stereotype.QSApi;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Scope;
//import org.springframework.messaging.support.MessageBuilder;
//import reactor.core.publisher.Flux;
//
///**
// * 从最开头的消息开始，逐步迁移到新的 Protobuf 消息
// */
//@QSApi
//public class HelloApi {
//
//    /**
//     * hello 消息订阅
//     */
//    @Bean(MessagePaths.HELLO)
//    @Scope("prototype")
//    public StreamSubscription helloSubscription(HelloSubscriptionBuilder helloBuilder,
//                                                ClientManager clientManager,
//                                                ClientLifecycleService clientLifecycleService) {
//        // TODO end_of_stream 主动关闭流
//        var helloSubscriptionHolder = helloBuilder.build();
//        var subs = helloSubscriptionHolder.subscription();
//        // 注册到 上下文后才持有 Client，所以必须 Deffer
//        // 收到 Hello 包后,向客户端发送 Hello_ACK, 表示服务器状态OK
//        helloSubscriptionHolder.reqFlux()
//                // subs 是后面在初始化的，所以 getConnectionID 必须 deffer 执行
//                .map(ignore-> clientManager.findClient(subs.getConnectionID())
//                        .orElseThrow(()->new IllegalStateException("")))
//                .flatMap(clientLifecycleService::startModules)
//                .doOnComplete(()->{
//                    // 返回之前要先保证服务器状态ok，也就是先启动服务器的各个模块，再启动客户端的各个模块
//                    helloSubscriptionHolder.respSink().tryEmitNext(new Object());
//                })
//                .subscribe();
//        return subs;
//    }
//
//    /**
//     * hello_ack 消息订阅
//     */
//    @Bean(MessagePaths.HELLO_ACK)
//    @Scope("prototype")
//    public StreamSubscription helloAckSubscription(HelloACKSubscriptionBuilder helloAckBuilder,
//                                                   ClientManager clientManager) {
//        var helloAckSubscriptionHolder = helloAckBuilder.build();
//        var helloAckSubscription = helloAckSubscriptionHolder.subscription();
//        var connectMsg = MessageBuilder.withPayload(ClientEvent.HAS_CONNECTED).build();
//
//        helloAckSubscriptionHolder.reqFlux()
//                        .map(ignore-> helloAckSubscription.getConnectionID())
//                        .flatMap(clientManager::getReactively)
//                        .flatMap(cli->cli.getComponentReactively(ClientStateMachineHolder.class))
//                        .map(ClientStateMachineHolder::getStateMachine)
//                        .subscribe(fsm->{
//                            fsm.sendEvents(Flux.just(connectMsg)).subscribe();
//                        });
//
//        return helloAckSubscription;
//    }
//
//
//
//}
