//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.dto.QuitGameReqDto;
//import icu.lyt0628.qs.api.dto.QuitGameRespDto;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.core.service.ClientLifecycleService;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//
///**
// * 退出游戏请求，客户端发起退出请求，响应后，由客户端断开Tcp连接
// */
//@Controller
//public class QuitGameRequestHandler implements RequestHandler<QuitGameReqDto, QuitGameRespDto> {
//    private final ClientLifecycleService clientLifecycleService;
//
//    public QuitGameRequestHandler(ClientLifecycleService clientLifecycleService) {
//        this.clientLifecycleService = clientLifecycleService;
//    }
//
//    @Override
//    public Mono<QuitGameRespDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        clientLifecycleService.quitGame(requestContext.getClient());
//        return Mono.just(new QuitGameRespDto());
//    }
//
//    private static final QuitGameMessageConvertor convertor = new QuitGameMessageConvertor();
//
//    @Override
//    public GameMessageConvertor<QuitGameReqDto, QuitGameRespDto> getConvertor() {
//        return convertor;
//    }
//
//    private static class QuitGameMessageConvertor implements GameMessageConvertor<QuitGameReqDto, QuitGameRespDto>{
//
//        @Override
//        public QuitGameReqDto convert(GameReq gameReq) {
//            return new QuitGameReqDto();
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            return builder;
//        }
//    }
//}
