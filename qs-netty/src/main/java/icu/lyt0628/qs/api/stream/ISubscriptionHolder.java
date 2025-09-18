package icu.lyt0628.qs.api.stream;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

public interface ISubscriptionHolder<TReq, TResp> {
    StreamSubscription subscription();
    Flux<TReq> reqFlux();
    Sinks.Many<TResp> respSink();
    // 想要有位置维持上下文的消息就必修修改api了
}
