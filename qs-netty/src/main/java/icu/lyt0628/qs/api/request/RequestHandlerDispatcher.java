package icu.lyt0628.qs.api.request;

import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;

public interface RequestHandlerDispatcher {
    Mono<GameResp> dispatch(GameReq gameReq, Entity client);
}