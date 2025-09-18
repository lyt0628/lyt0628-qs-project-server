package icu.lyt0628.qs.api.stream;

import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;



@Setter
@RequiredArgsConstructor
@Getter
public class DefaultStreamSubscription
                        implements StreamSubscription {
    String connectionID;
    private final String path;
    private final Flux<GameResp> respFlux;
    private final Sinks.Many<GameReq> reqSink;


}
