package top.kzre.neframework.envelope;

import reactor.core.publisher.Flux;
import top.kzre.neframework.envelope.protocol.Envelope;

public interface StreamRequestSender {
    /**
     * 向客户端发送一个请求，期待流式响应
     */
    Flux<Envelope> sendStreamRequest(Envelope envelope);
}
