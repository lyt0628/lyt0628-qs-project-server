//package icu.lyt0628.qs;
//
//import icu.lyt0628.qs.api.request.RequestHandlerDispatcher;
//import icu.lyt0628.qs.core.ClientManager;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.ReqType;
//import io.netty.channel.ChannelHandlerContext;
//import io.netty.channel.ChannelInboundHandlerAdapter;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.context.annotation.Scope;
//import org.springframework.stereotype.Component;
//
///**
// * 处理请求响应类型的处理器. 虽然有些
// * api 也是请求响应模型，但是它们在内部维护了状态，因此
// * 不放到这里处理
// */
//@Slf4j
////@ChannelHandler.Sharable // 请求响应类型的api，类似于 HTTP，应该是无状态的
//@Component // 我还没有能力处理这里并发，
//@Scope("prototype")
//public class RequestMessageHandler extends ChannelInboundHandlerAdapter {
//    private final RequestHandlerDispatcher dispatcher;
//    private final ClientManager clientManager;
//
//    public RequestMessageHandler(RequestHandlerDispatcher dispatcher, ClientManager clientManager) {
//        this.dispatcher = dispatcher;
//        this.clientManager = clientManager;
//    }
//
//    @Override
//    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
//        if (!(msg instanceof GameReq gameReq)) {
//            ctx.fireChannelRead(msg);
//            return;
//        }
//        if(gameReq.getHeader().getType() != ReqType.REQ_TYPE_REQ){
//            ctx.fireChannelRead(gameReq);
//            return;
//        }
//        clientManager.findClient(ctx.channel().id().asLongText())
//                        .ifPresent(client->{
//                            dispatcher.dispatch(gameReq, client)
//                                    // 明确调度到工作线程，避免加锁
////                .subscribeOn(Schedulers.immediate())
//                                    // 提交到事件循环写出数据
//                                    .doOnNext(gameResp -> ctx.channel().eventLoop()
//                                            .execute(()->ctx.writeAndFlush(gameResp)))
//                                    .subscribe();
//                        });
//
//    }
//}
