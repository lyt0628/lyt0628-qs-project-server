//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.dto.ResetWorldReqDto;
//import icu.lyt0628.qs.api.dto.ResetWorldRespDto;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.core.system.WorldSystem;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//import top.kzre.neframework.core.Entity;
//
///**
// * 重置大世界里的 monster 的请求.需要检测当前状态
// * TODO 为了校验，我们还是得维护玩家状态机才行
// */
//@Controller
//public class ResetWorldRequestHandler implements RequestHandler<ResetWorldReqDto, ResetWorldRespDto> {
//    private final WorldSystem worldSystem;
//
//    public ResetWorldRequestHandler(WorldSystem worldSystem) {
//        this.worldSystem = worldSystem;
//    }
//
//    @Override
//    public Mono<ResetWorldRespDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        Entity client = requestContext.getClient();
//        return worldSystem.resetWorld(client)
//                .then(Mono.just(new ResetWorldRespDto()));
//    }
//
//    private static final ResetWorldRequestMessageConvertor convertor = new ResetWorldRequestMessageConvertor();
//    @Override
//    public GameMessageConvertor<ResetWorldReqDto, ResetWorldRespDto> getConvertor() {
//        return convertor;
//    }
//
//    private static class ResetWorldRequestMessageConvertor implements GameMessageConvertor<ResetWorldReqDto, ResetWorldRespDto>
//    {
//
//        @Override
//        public ResetWorldReqDto convert(GameReq gameReq) {
//            return new ResetWorldReqDto();
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            return builder;
//        }
//    }
//}
