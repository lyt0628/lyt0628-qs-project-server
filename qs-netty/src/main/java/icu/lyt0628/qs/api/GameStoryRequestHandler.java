//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.dto.GameStoryDto;
//import icu.lyt0628.qs.api.dto.GameStoryReqDto;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.core.service.story.GameStoryService;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import icu.lyt0628.qs.proto.msg.v1.CS_GameStoryResp;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//
//@Controller
//public class GameStoryRequestHandler implements RequestHandler<GameStoryReqDto, GameStoryDto> {
//    private final GameStoryService storyService;
//
//    public GameStoryRequestHandler(GameStoryService storyService) {
//        this.storyService = storyService;
//    }
//
//    @Override
//    public Mono<GameStoryDto> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        GameStoryReqDto data = (GameStoryReqDto) domain;
//        var storyId = data.getStoryId();
//        return storyService.getById(storyId)
//                .map(story->new GameStoryDto(story.getActIds()));
//    }
//    private static final GameStoryMessageConvertor convertor= new GameStoryMessageConvertor();
//    @Override
//    public GameMessageConvertor<GameStoryReqDto, GameStoryDto> getConvertor() {
//        return convertor;
//    }
//
//    private static class  GameStoryMessageConvertor implements GameMessageConvertor<GameStoryReqDto, GameStoryDto>{
//
//        @Override
//        public GameStoryReqDto convert(GameReq gameReq) {
//            return new GameStoryReqDto(gameReq.getReference());
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            GameStoryDto data = (GameStoryDto) domain;
//            builder.setCsGameStoryResp(CS_GameStoryResp.newBuilder()
//                            .addAllActIds(data.getActIds())
//                    .build());
//            return builder;
//        }
//    }
//}
