//package icu.lyt0628.qs.api.stream;
//
//import icu.lyt0628.qs.core.ComponentBase;
//import icu.lyt0628.qs.core.client.ConnectionHolder;
//import io.netty.channel.ChannelHandlerContext;
//import lombok.Getter;
//import lombok.Setter;
//import org.springframework.stereotype.Component;
//import reactor.core.publisher.Mono;
//
//import java.util.List;
//
///**
// * 事件流分两个层级管理，一是在 api 中定义的事件流，是全局的，
// * 服务器共享的事件流. 这个层级的事件流的生命周期与服务器一致
// * 因此直接使用 Spring 上下文管理.
// * 往下，就是作为组件实现的 这个事件流Manager， 生命周期与客户端
// * 连接一致，因此作为客户端组件实现.
// *
// * TODO holder 不要和其他组件复合
// */
//
//@Getter
//@Setter
//@Component
//public class ClientSubscriptionManager extends ComponentBase
//        implements ConnectionHolder, HierarchySubscriptionManager {
//    SubscriptionManager parent;
//    GenericSubscriptionManager registry;
//
//    @Override
//    public void register(StreamSubscription subs) {
//        registry.register(subs);
//    }
//
//    @Override
//    public void completeRequest(StreamSubscription streamSubscription) {
//        registry.completeRequest(streamSubscription);
//        parent.completeRequest(streamSubscription);
//    }
//
//    @Override
//    public Mono<StreamSubscription> getSubscriptionReactively(String path) {
//        return registry.getSubscriptionReactively(path)
//                .cache()
//                .hasElement()
//                .flatMap(has -> has
//                        ? registry.getSubscriptionReactively(path)
//                        : parent.getSubscriptionReactively(path));
//    }
//
//    @Override
//    public List<StreamSubscription> getAll() {
//        return registry.getAll();
//    }
//
//    /**
//     * 避免直接竞争，添加好锁
//     */
//    @Override
//    public ChannelHandlerContext getChannelHandlerContext() {
//        return registry.getChannelHandlerContext();
//    }
//}
