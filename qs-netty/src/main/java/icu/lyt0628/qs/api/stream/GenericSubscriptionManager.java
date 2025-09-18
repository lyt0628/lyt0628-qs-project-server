package icu.lyt0628.qs.api.stream;

import io.netty.channel.ChannelHandlerContext;
import lombok.Getter;
import reactor.core.Disposable;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 基本的事件上下文实现. 处理路径到订阅的map
 *  * TODO 关闭连接时候，释放所有的订阅
 */
public class GenericSubscriptionManager implements SubscriptionManager {
    @Getter
    private final ChannelHandlerContext channelHandlerContext;
    private final ConcurrentMap<String, Disposable> disposableMap = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, StreamSubscription> subscriptionMap = new ConcurrentHashMap<>();

    public GenericSubscriptionManager(ChannelHandlerContext channelHandlerContext) {
        this.channelHandlerContext = channelHandlerContext;
    }


    @Override
    public void register(StreamSubscription subs) {

        var path = subs.getPath();
        var disposable = subs.getRespFlux()
                .subscribe((resp)->{
            channelHandlerContext.channel().eventLoop()
                    .execute(()->channelHandlerContext.writeAndFlush(resp));

            // 出方向是取消
            if(resp.getHeader().getEndOfStream()){
                var disp = disposableMap.remove(path);
                disp.dispose();
            }
        });

        disposableMap.put(path, disposable);
        subscriptionMap.put(path, subs);
        subs.setConnectionID(channelHandlerContext.channel().id().asLongText());
    }

    @Override
    public void completeRequest(StreamSubscription subs) {
        var path = subs.getPath();
        // 入方向是完成
        if(subscriptionMap.remove(path) != null){
            subs.getReqSink().tryEmitComplete();
        }
    }

    @Override
    public Mono<StreamSubscription> getSubscriptionReactively(String path) {
        return Mono.justOrEmpty(subscriptionMap.get(path));
    }

    @Override
    public List<StreamSubscription> getAll() {
        return subscriptionMap.values().stream().toList();
    }


}
