//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.dto.PlayerStoryContextReqDto;
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.core.service.player.story.PlayerStoryContextService;
//import icu.lyt0628.qs.model.player.PlayerStoryContext;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//import top.kzre.negame.util.ClientEntityUtils;
//
//@Slf4j
//@Controller
//public class PlayerStoryContextRequestHandler implements RequestHandler<PlayerStoryContextReqDto, PlayerStoryContext> {
//    private final PlayerStoryContextService playerStoryContextService;
//
//    public PlayerStoryContextRequestHandler(PlayerStoryContextService playerStoryContextService) {
//        this.playerStoryContextService = playerStoryContextService;
//    }
//
//    @Override
//    public Mono<PlayerStoryContext> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        var playerOpt = ClientEntityUtils.findPlayerId(requestContext.getClient());
//        if(playerOpt.isEmpty()){
//            return Mono.error(new IllegalStateException());
//        }
//        String playerId = playerOpt.get();
//
//        return playerStoryContextService.getMainStoryContextByPlayerId(playerId)
//                .doOnNext(context -> log.info("[PlayerStoryContext] Returning context: " +
//                                "storyId={}, currentAct={}, actCompleted={}, completed={}, activeChapterEvents={}, completedChapters={}",
//                        context.getStoryId(),
//                        context.getCurrentAct(),
//                        context.isActCompleted(),
//                        context.isCompleted(),
//                        context.getActiveChapterEvents(),
//                        context.getCompletedChapters()));
//    }
//
//    private static final PlayerStoryContextRequestMessageConvertor convertor = new PlayerStoryContextRequestMessageConvertor();
//
//    @Override
//    public GameMessageConvertor<PlayerStoryContextReqDto, PlayerStoryContext> getConvertor() {
//        return convertor;
//    }
//
//    private static class PlayerStoryContextRequestMessageConvertor
//            implements GameMessageConvertor<PlayerStoryContextReqDto, PlayerStoryContext> {
//
//        @Override
//        public PlayerStoryContextReqDto convert(GameReq gameReq) {
//            var data = new PlayerStoryContextReqDto();
//            data.setPlayerId(gameReq.getReference());
//            return data;
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            PlayerStoryContext data = (PlayerStoryContext) domain;
//            icu.lyt0628.qs.proto.model.player.v1.PlayerStoryContext.Builder contextBuilder =
//                    icu.lyt0628.qs.proto.model.player.v1.PlayerStoryContext.newBuilder();
//
//            // storyId 正常不应为空，记录错误以便排查
//            if (data.getStoryId() != null) {
//                contextBuilder.setStoryId(data.getStoryId());
//            } else {
//                log.error("[PlayerStoryContext] storyId is null for player: {}", data.getPlayerId());
//            }
//
//            if (data.getCurrentAct() != null) {
//                contextBuilder.setCurrentAct(data.getCurrentAct());
//            }
//
//            contextBuilder.setCompleted(data.isCompleted());
//            contextBuilder.setActCompleted(data.isActCompleted());
//
//            if (data.getActiveChapterEvents() != null) {
//                contextBuilder.putAllActiveChapterEvents(data.getActiveChapterEvents());
//            }
//
//            if (data.getCompletedChapters() != null) {
//                contextBuilder.addAllCompletedChapters(data.getCompletedChapters());
//            }
//
//            builder.setPlayerStoryContext(contextBuilder.build());
//            return builder;
//        }
//    }
//}