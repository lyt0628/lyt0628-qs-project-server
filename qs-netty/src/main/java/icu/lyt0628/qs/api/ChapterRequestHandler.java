//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.dto.ChapterDto;
//import icu.lyt0628.qs.api.dto.ChapterReqDto;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.api.util.DtoUtils;
//import icu.lyt0628.qs.core.service.story.ChapterService;
//import icu.lyt0628.qs.core.service.story.EventService;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import icu.lyt0628.qs.proto.msg.v1.CS_ChapterResp;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//
//@Controller
//public class ChapterRequestHandler implements RequestHandler<ChapterReqDto, ChapterDto> {
//    private final ChapterService chapterService;
//    private final EventService eventService;
//
//    public ChapterRequestHandler(ChapterService chapterService, EventService eventService) {
//        this.chapterService = chapterService;
//        this.eventService = eventService;
//    }
//
//    @Override
//    public Mono<ChapterDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        ChapterReqDto data = (ChapterReqDto) domain;
//        var chapterId = data.getChapterId();
//        return chapterService.getById(chapterId)
//                .flatMap(chapter -> {
//                    String rootEventId = chapter.getStartEventId();
//                    return eventService.getEdgesBySourceId(rootEventId)
//                            .collectList()
//                            .map(edges->new ChapterDto(rootEventId, edges));
//                });
//    }
//
//    private static final ChapterRequestMessageConvertor convertor = new ChapterRequestMessageConvertor();
//    @Override
//    public GameMessageConvertor<ChapterReqDto, ChapterDto> getConvertor() {
//        return convertor;
//    }
//    private static class ChapterRequestMessageConvertor implements GameMessageConvertor<ChapterReqDto, ChapterDto>
//    {
//
//        @Override
//        public ChapterReqDto convert(GameReq gameReq) {
//
//            return new ChapterReqDto(gameReq.getReference());
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            ChapterDto data = (ChapterDto) domain;
//
//            builder.setCsChapterResp(CS_ChapterResp.newBuilder()
//                    .setRoot(data.getRoot())
//                    .addAllEdges(data.getEdges().stream().map(DtoUtils::convert).toList()));
//            return builder;
//        }
//    }
//}
