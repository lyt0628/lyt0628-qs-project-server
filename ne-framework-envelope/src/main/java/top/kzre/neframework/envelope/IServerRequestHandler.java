package top.kzre.neframework.envelope;

import reactor.core.publisher.Mono;

public interface IServerRequestHandler<TReq, TResp> {
    Mono<TResp> handle(TReq request, RequestContext context);
}