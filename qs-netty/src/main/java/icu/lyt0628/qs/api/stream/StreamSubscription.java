package icu.lyt0628.qs.api.stream;


import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;


/**
 * 这个定义的处理要考虑工作模式，
 * 但 Api 来，这个是处理双向流的. 这些消息 api
 */
public interface StreamSubscription {
    void setConnectionID(String connectionID);
    String getConnectionID();
    String getPath();
    Flux<GameResp> getRespFlux();
    Sinks.Many<GameReq> getReqSink();


}

