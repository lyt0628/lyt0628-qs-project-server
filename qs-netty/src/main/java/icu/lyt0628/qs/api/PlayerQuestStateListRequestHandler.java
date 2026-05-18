//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.api.util.DtoUtils;
//import icu.lyt0628.qs.core.service.player.PlayerQuestQueryService;
//import icu.lyt0628.qs.model.player.PlayerQuestState;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import icu.lyt0628.qs.proto.model.player.v1.PlayerQuestStateList;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//import top.kzre.neframework.core.Entity;
//import top.kzre.negame.util.ClientEntityUtils;
//
//import java.util.List;
//import java.util.Optional;
//
//@Slf4j
//@Controller
//public class PlayerQuestStateListRequestHandler implements RequestHandler<Object, List<PlayerQuestState>> {
//    private final PlayerQuestQueryService playerQuestLifecyclesService;
//
//    public PlayerQuestStateListRequestHandler(PlayerQuestQueryService playerQuestLifecyclesService) {
//        this.playerQuestLifecyclesService = playerQuestLifecyclesService;
//    }
//
//    @Override
//    public Mono<List<PlayerQuestState>> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        Entity client = requestContext.getClient();
//        Optional<String> playerOpt = ClientEntityUtils.findPlayerId(client);
//        if(playerOpt.isEmpty()){
//            return Mono.error(new IllegalStateException()   );
//        }
//        String playerId = playerOpt.get();
//        log.info("[PlayerQuestStateList] Request received for playerId: {}", playerId);
//
//        return playerQuestLifecyclesService.getAllVisiblePlayerQuestStates(playerId)
//                .collectList()
//                .doOnNext(list -> log.info("[PlayerQuestStateList] Returning {} quest states for playerId: {}",
//                        list.size(), playerId))
//                .doOnError(e -> log.error("[PlayerQuestStateList] Error fetching quest states for playerId: {}",
//                        playerId, e));
//    }
//
//    private static final PlayerQuestStateListRequestHandlerMessageConvertor convertor =
//            new PlayerQuestStateListRequestHandlerMessageConvertor();
//
//    @Override
//    public GameMessageConvertor<Object, List<PlayerQuestState>> getConvertor() {
//        return convertor;
//    }
//
//    private static class PlayerQuestStateListRequestHandlerMessageConvertor
//            implements GameMessageConvertor<Object, List<PlayerQuestState>> {
//
//        @Override
//        public Object convert(GameReq gameReq) {
//            return this;
//        }
//
//        @SuppressWarnings("unchecked")
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            List<PlayerQuestState> data = (List<PlayerQuestState>) domain;
//            log.debug("[PlayerQuestStateList] Converting response with {} states", data.size());
//
//            return builder.setPlayerQuestStateList(PlayerQuestStateList.newBuilder()
//                    .addAllStates(data.stream()
//                            .map(state -> icu.lyt0628.qs.proto.model.player.v1.PlayerQuestState.newBuilder()
//                                    .setPlayerId(state.getPlayerId())
//                                    .setQuestId(state.getQuestId())
//                                    .setState(DtoUtils.convert(state.getState()))
//                                    .build())
//                            .toList())
//                    .build());
//        }
//    }
//}