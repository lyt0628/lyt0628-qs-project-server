package top.kzre.neframework.envelope;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 非泛型请求执行器，封装了序列化、发送、反序列化的完整逻辑。
 */
public interface RequestExecutor {
    Mono<Object> execute(RequestSender sender, Object request);

    Flux<Object> executeStream(StreamRequestSender streamSender, Object request);
}