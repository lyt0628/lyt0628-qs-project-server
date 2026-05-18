package icu.lyt0628.qs.api.request;

import reactor.core.publisher.Mono;

/**
 * 请求消息，用于请求响应模型. 不可能封装成Spring 那样子.
 * 因为基本上，只用与
 */
public interface RequestHandler<TReq, TResp> {

    // 这边不能直接把流暴露出来，要不没办法控制上下文，
    // 暂且先用类似于 Tomcat 的分发模式吧
    // 这个 的调用使用闭包来维持请求回调的生命周期，防止end_of_stream 这个来自客户端的资源设置
    Mono<TResp> handle(Object domain, RequestContext requestContext, ResponseContext responseContext);

    GameMessageConvertor<TReq, TResp> getConvertor();
}
