package icu.lyt0628.qs.api.request;

import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import reactor.core.publisher.Mono;

public interface RequestHandlerDispatcher {
    Mono<GameResp> dispatch(GameReq gameReq, Entity client);
}