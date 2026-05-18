package top.kzre.neframework.envelope;

import reactor.core.publisher.Flux;

public interface IServerStreamRequestHandler<TReq, TResp> {
    Flux<TResp> handle(TReq request, RequestContext context);
}