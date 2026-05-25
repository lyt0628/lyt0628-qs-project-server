package top.kzre.neframework.envelope;

import reactor.core.publisher.Mono;
import top.kzre.neframework.envelope.protocol.Envelope;

public interface RequestSender {
    /**
     * 向客户端发送一个请求，期待单个响应
     */
    Mono<Envelope> sendRequest(Envelope envelope);

}