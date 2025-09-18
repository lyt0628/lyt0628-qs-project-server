package icu.lyt0628.qs.api.stream;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;


public record DefaultSubscriptionHolder<TReq, TResp>(StreamSubscription subscription, Flux<TReq> reqFlux,
                                                     Sinks.Many<TResp> respSink)
        implements ISubscriptionHolder<TReq, TResp> {
}
