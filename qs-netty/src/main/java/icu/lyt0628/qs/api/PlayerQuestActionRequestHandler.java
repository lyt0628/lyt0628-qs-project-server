//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.core.model.PlayerQuestAction;
//import icu.lyt0628.qs.core.service.player.PlayerQuestLifecyclesService;
//import icu.lyt0628.qs.model.player.PlayerQuestState;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import icu.lyt0628.qs.proto.model.quest.v1.QuestObjectiveProgress;
//import icu.lyt0628.qs.proto.msg.v1.CsPlayerQuestAction;
//import icu.lyt0628.qs.proto.msg.v1.ScPlayerQuestActionResult;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//import top.kzre.neframework.core.Entity;
//import top.kzre.negame.util.ClientEntityUtils;
//
//import java.util.Optional;
//
//@Slf4j
//@Controller
//public class PlayerQuestActionRequestHandler
//        implements RequestHandler<PlayerQuestActionRequestHandler.RequestModel, PlayerQuestActionRequestHandler.ResponseModel> {
//
//    // 内部模型
//    public record RequestModel(PlayerQuestAction action, String questId) {}
//    public record ResponseModel(icu.lyt0628.qs.model.player.PlayerQuestState state) {}
//
//    private final PlayerQuestLifecyclesService questLifecyclesService;
//    private static final MessageConvertor CONVERTOR = new MessageConvertor();
//
//    public PlayerQuestActionRequestHandler(PlayerQuestLifecyclesService questLifecyclesService) {
//        this.questLifecyclesService = questLifecyclesService;
//    }
//
//    @Override
//    public Mono<ResponseModel> handle(Object domain, RequestContext requestContext,
//                                      ResponseContext responseContext) {
//        RequestModel data = (RequestModel) domain;
//        Entity client = requestContext.getClient();
//        Optional<String> playerOpt = ClientEntityUtils.findPlayerId(client);
//        if(playerOpt.isEmpty()){
//            return Mono.error(new IllegalStateException()   );
//        }
//        String playerId = playerOpt.get();
//        String questId = data.questId();
//
//        log.info("[QuestAction] Handling action: {}, questId: {}, playerId: {}", data.action(), questId, playerId);
//
//        Mono<icu.lyt0628.qs.model.player.PlayerQuestState> stateMono = switch (data.action()) {
//            case ACCEPT -> questLifecyclesService.acceptQuest(playerId, questId)
//                    .doOnSuccess(s -> log.info("[QuestAction] ACCEPT success, state={}", s.getState()));
//            case ABANDON -> questLifecyclesService.abandonQuest(playerId, questId)
//                    .doOnSuccess(s -> log.info("[QuestAction] ABANDON success, state={}", s.getState()));
//            case CLAIM_REWARD -> questLifecyclesService.claimReward(client, playerId, questId)
//                    .doOnSuccess(s -> log.info("[QuestAction] CLAIM_REWARD success, state={}", s.getState()));
//            case TRACE -> questLifecyclesService.traceQuest(playerId, questId)
//                    .doOnSuccess(s -> log.info("[QuestAction] TRACE success, state={}", s.getState()));
//            case UNTRACE -> questLifecyclesService.untraceQuest(playerId, questId)
//                    .doOnSuccess(s -> log.info("[QuestAction] UNTRACE success, state={}", s.getState()));
//            default -> Mono.error(new UnsupportedOperationException("Unsupported action: " + data.action()));
//        };
//
//        return stateMono
//                .doOnError(e -> log.error("[QuestAction] {} failed: questId={}, error={}", data.action(), questId, e.getMessage()))
//                .map(ResponseModel::new);
//    }
//
//    @Override
//    public GameMessageConvertor<RequestModel, ResponseModel> getConvertor() {
//        return CONVERTOR;
//    }
//
//    // ---------- 转换器 ----------
//    private static class MessageConvertor implements GameMessageConvertor<RequestModel, ResponseModel> {
//
//        @Override
//        public RequestModel convert(GameReq gameReq) {
//            CsPlayerQuestAction csAction = gameReq.getCsPlayerQuestAction();
//            PlayerQuestAction action = convertAction(csAction.getAction());
//            return new RequestModel(action, csAction.getQuestId());
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            if (domain instanceof ResponseModel(PlayerQuestState state)) {
//                if (state != null) {
//                    ScPlayerQuestActionResult.Builder resultBuilder = ScPlayerQuestActionResult.newBuilder()
//                            .setQuestId(state.getQuestId())
//                            .setState(convertQuestState(state.getState()))
//                            .setIsTracing(state.isTracked());
//
//                    var objectives = state.getObjectiveStates();
//                    if (objectives != null) {
//                        for (icu.lyt0628.qs.model.player.QuestObjectiveProgress obj : objectives) {
//                            resultBuilder.addObjectives(
//                                    QuestObjectiveProgress.newBuilder()
//                                            .setObjectiveId(obj.objectiveId())
//                                            .setCurrentCount(obj.count())
//                                            .build()
//                            );
//                        }
//                    }
//                    builder.setScPlayerQuestActionResult(resultBuilder.build());
//                }
//            }
//            return builder;
//        }
//
//        private PlayerQuestAction convertAction(icu.lyt0628.qs.proto.model.player.v1.PlayerQuestAction protoAction) {
//            return switch (protoAction) {
//                case PLAYER_QUEST_ACTION_ACCEPT -> PlayerQuestAction.ACCEPT;
//                case PLAYER_QUEST_ACTION_ABANDON -> PlayerQuestAction.ABANDON;
//                case PLAYER_QUEST_ACTION_CLAIM_REWARD -> PlayerQuestAction.CLAIM_REWARD;
//                case PLAYER_QUEST_ACTION_TRACE -> PlayerQuestAction.TRACE;
//                case PLAYER_QUEST_ACTION_UNTRACE -> PlayerQuestAction.UNTRACE;
//                default -> throw new IllegalArgumentException("Unsupported proto action: " + protoAction);
//            };
//        }
//
//        private icu.lyt0628.qs.proto.model.player.v1.QuestState convertQuestState(icu.lyt0628.qs.model.quest.QuestState state) {
//            return switch (state) {
//                case LOCKED -> icu.lyt0628.qs.proto.model.player.v1.QuestState.QUEST_STATE_LOCKED;
//                case NOT_STARTED -> icu.lyt0628.qs.proto.model.player.v1.QuestState.QUEST_STATE_NOT_STARTED;
//                case ACTIVE -> icu.lyt0628.qs.proto.model.player.v1.QuestState.QUEST_STATE_ACTIVE;
//                case COMPLETED -> icu.lyt0628.qs.proto.model.player.v1.QuestState.QUEST_STATE_COMPLETED;
//                case CLAIMED -> icu.lyt0628.qs.proto.model.player.v1.QuestState.QUEST_STATE_CLAIMED;
//                case FAILED -> icu.lyt0628.qs.proto.model.player.v1.QuestState.QUEST_STATE_FAILED;
//                case EXPIRED -> icu.lyt0628.qs.proto.model.player.v1.QuestState.QUEST_STATE_EXPIRED;
//            };
//        }
//    }
//}