//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.dto.ActDto;
//import icu.lyt0628.qs.api.dto.ActReqDto;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.core.service.story.ActService;
//import icu.lyt0628.qs.core.service.story.ChapterService;
//import icu.lyt0628.qs.model.story.Chapter;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import icu.lyt0628.qs.proto.msg.v1.CS_ActResp;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//
//@Controller
//public class ActRequestHandler implements RequestHandler<ActReqDto, ActDto> {
//    private final ActService actService;
//    private final ChapterService chapterService;
//
//    public ActRequestHandler(ActService actService, ChapterService chapterService) {
//        this.actService = actService;
//        this.chapterService = chapterService;
//    }
//
//    @Override
//    public Mono<ActDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        ActReqDto data = (ActReqDto) domain;
//        String actId = data.getActId();
//
//        return actService.getById(actId)
//                .flatMap(act -> chapterService.getAllByActId(act.getId())
//                        .map(Chapter::getId)
//                        .collectList()
//                        .map(chptIds->new ActDto(chptIds, act.isEnd())));
//    }
//
//
//
//    private static final ActRequestMessageConvertor convertor = new ActRequestMessageConvertor();
//    @Override
//    public GameMessageConvertor<ActReqDto, ActDto> getConvertor() {
//        return convertor;
//    }
//
//    private static class ActRequestMessageConvertor implements GameMessageConvertor<ActReqDto, ActDto>
//    {
//
//        @Override
//        public ActReqDto convert(GameReq gameReq) {
//            return new ActReqDto(gameReq.getReference());
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            ActDto data = (ActDto) domain;
//            builder.setCsActResp(CS_ActResp.newBuilder()
//                            .addAllChapters(data.getChapterIds())
//                            .setIsEnd(data.isEnd())
//                    .build());
//            return builder;
//        }
//    }
//}