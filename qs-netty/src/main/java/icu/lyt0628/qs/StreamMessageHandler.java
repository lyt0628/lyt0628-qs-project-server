//package icu.lyt0628.qs;
//
//import icu.lyt0628.qs.api.stream.SubscriptionManager;
//import icu.lyt0628.qs.core.ClientManager;
//import icu.lyt0628.qs.core.client.ClientGameEventFacadeHolder;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.ReqType;
//import io.netty.channel.ChannelHandler;
//import io.netty.channel.ChannelHandlerContext;
//import io.netty.channel.ChannelInboundHandlerAdapter;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Component;
//import reactor.core.publisher.Mono;
//
///**
// * 旧协议流消息处理器（兼容过渡期）。
// * 仅处理 STREAM 类型的 GameReq 和旧的 RESP 类型响应。
// * 新协议 Envelope 的响应已由 ResponseMessageHandler 接管。
// */
//@Slf4j
//@Component
//@ChannelHandler.Sharable
//public class StreamMessageHandler extends ChannelInboundHandlerAdapter {
//
//    private final ClientManager clientManager;
//
//    public StreamMessageHandler(ClientManager clientManager) {
//        this.clientManager = clientManager;
//    }
//
//    @Override
//    public void channelRead(ChannelHandlerContext ctx, Object msg) {
//        if (!(msg instanceof GameReq gameReq)) {
//            ctx.fireChannelRead(msg);
//            return;
//        }
//        ReqType type = gameReq.getHeader().getType();
//        if (type == ReqType.REQ_TYPE_STREAM) {
//            handleStream(ctx, gameReq);
//        } else if (type == ReqType.REQ_TYPE_RESP) {
//            handleResponse(ctx, gameReq);
//        } else {
//            // 其他类型透传（例如可能包含新协议的请求，但应由上游剥离）
//            ctx.fireChannelRead(msg);
//        }
//    }
//
//    private void handleResponse(ChannelHandlerContext ctx, GameReq gameReq) {
//        String connID = ctx.channel().id().asLongText();
//        clientManager.findClient(connID).ifPresent(client -> {
//            ClientGameEventFacadeHolder holder = client.requireComponent(ClientGameEventFacadeHolder.class);
//            if (holder != null) {
//                holder.getFacade().onResponseMessage(gameReq);
//            }
//        });
//    }
//
//    private void handleStream(ChannelHandlerContext ctx, GameReq gameReq) {
//        String connID = ctx.channel().id().asLongText();
//        Mono.justOrEmpty(gameReq)
//                .flatMap(req ->
//                        clientManager.getReactively(connID)
//                                .map(cli -> cli.requireComponent(SubscriptionManager.class))
//                                .flatMap(subsManager -> subsManager
//                                        .getSubscriptionReactively(req.getHeader().getPath())
//                                        .doOnNext(subs -> {
//                                            log.debug("Client Msg reached for path={}", req.getHeader().getPath());
//                                            subs.getReqSink().tryEmitNext(req);
//                                            if (req.getHeader().getEndOfStream()) {
//                                                subsManager.completeRequest(subs);
//                                            }
//                                        })
//                                )
//                )
//                .subscribe();
//    }
//}