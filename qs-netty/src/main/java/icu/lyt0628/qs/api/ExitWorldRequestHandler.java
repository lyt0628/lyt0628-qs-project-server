//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.dto.ExitWorldReqDto;
//import icu.lyt0628.qs.api.dto.ExitWorldRespDto;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.core.service.ClientLifecycleService;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//import top.kzre.neframework.core.Entity;
//
///**
// * 退出大世界请求
// */
//@Controller
//public class ExitWorldRequestHandler implements RequestHandler<ExitWorldReqDto, ExitWorldRespDto> {
//    private final ClientLifecycleService clientLifecycleService;
//
//    public ExitWorldRequestHandler(ClientLifecycleService clientLifecycleService) {
//        this.clientLifecycleService = clientLifecycleService;
//    }
//
//    @Override
//    public Mono<ExitWorldRespDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        Entity client = requestContext.getClient();
//        return clientLifecycleService.exitWorld(client)
//                .then(Mono.just(new ExitWorldRespDto()));
//    }
//
//    private static final ExitWorldMessageConvertor convertor = new ExitWorldMessageConvertor();
//
//    @Override
//    public GameMessageConvertor<ExitWorldReqDto, ExitWorldRespDto> getConvertor() {
//        return convertor;
//    }
//
//    private static class ExitWorldMessageConvertor implements GameMessageConvertor<ExitWorldReqDto, ExitWorldRespDto>
//    {
//
//        @Override
//        public ExitWorldReqDto convert(GameReq gameReq) {
//            return new ExitWorldReqDto();
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            return builder;
//        }
//    }
//}
