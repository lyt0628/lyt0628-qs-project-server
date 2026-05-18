//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.dto.UnityTimelineReqDto;
//import icu.lyt0628.qs.api.dto.UnityTimelineRespDto;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//
///**
// * 请求Unity Timeline 资源
// */
//@Slf4j
//@Controller
//public class UnityTimelineRequestHandler
//    implements RequestHandler<UnityTimelineReqDto, UnityTimelineRespDto> {
//    @Override
//    public Mono<UnityTimelineRespDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        UnityTimelineReqDto req = (UnityTimelineReqDto) domain;
//        return Mono.just(new UnityTimelineRespDto());
//    }
//
//    private static final UnityTimelineMessageConvertor convertor = new UnityTimelineMessageConvertor();
//    @Override
//    public GameMessageConvertor<UnityTimelineReqDto, UnityTimelineRespDto> getConvertor() {
//        return convertor;
//    }
//
//    private static class UnityTimelineMessageConvertor
//        implements GameMessageConvertor<UnityTimelineReqDto, UnityTimelineRespDto>
//    {
//
//        @Override
//        public UnityTimelineReqDto convert(GameReq gameReq) {
//            return null;
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder gameResp, Object domain) {
//            return null;
//        }
//    }
//}
