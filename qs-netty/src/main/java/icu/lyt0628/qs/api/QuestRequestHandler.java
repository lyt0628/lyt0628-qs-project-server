//package icu.lyt0628.qs.api;
//
//import icu.lyt0628.qs.api.request.GameMessageConvertor;
//import icu.lyt0628.qs.api.request.RequestContext;
//import icu.lyt0628.qs.api.request.RequestHandler;
//import icu.lyt0628.qs.api.request.ResponseContext;
//import icu.lyt0628.qs.api.util.DtoUtils;
//import icu.lyt0628.qs.core.service.quest.QuestQueryService;
//import icu.lyt0628.qs.model.quest.AcceptableQuest;
//import icu.lyt0628.qs.model.quest.EventWatchQuest;
//import icu.lyt0628.qs.model.quest.Quest;
//import icu.lyt0628.qs.proto.GameReq;
//import icu.lyt0628.qs.proto.GameResp;
//import icu.lyt0628.qs.proto.model.quest.v1.QuestBase;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Mono;
//
//@Slf4j
//@Controller
//public class QuestRequestHandler implements RequestHandler<String, Quest> {
//    private final QuestQueryService questQueryService;
//
//    public QuestRequestHandler(QuestQueryService questQueryService) {
//        this.questQueryService = questQueryService;
//    }
//
//    @Override
//    public Mono<Quest> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        String questId = (String) domain;
//        log.info("[QuestRequestHandler] Handling request for questId: {}", questId);
//        return questQueryService.getQuest(questId)
//                .doOnNext(quest -> log.info("[QuestRequestHandler] Returning quest: id={}, type={}",
//                        quest.getId(), quest.getClass().getSimpleName()))
//                .doOnError(e -> log.error("[QuestRequestHandler] Error fetching quest: {}", questId, e));
//    }
//
//    private static final QuestRequestHandlerGameMessageConvertor convertor = new QuestRequestHandlerGameMessageConvertor();
//
//    @Override
//    public GameMessageConvertor<String, Quest> getConvertor() {
//        return convertor;
//    }
//
//    private static class QuestRequestHandlerGameMessageConvertor
//            implements GameMessageConvertor<String, Quest> {
//
//        @Override
//        public String convert(GameReq gameReq) {
//            return gameReq.getReference();
//        }
//
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            if (domain instanceof AcceptableQuest acceptableQuest) {
//                log.debug("[QuestRequestHandler] Converting AcceptableQuest: id={}", acceptableQuest.getId());
//                builder.setQuest(icu.lyt0628.qs.proto.model.quest.v1.Quest.newBuilder()
//                        .setAcceptableQuest(icu.lyt0628.qs.proto.model.quest.v1.AcceptableQuest.newBuilder()
//                                .setBase(QuestBase.newBuilder()
//                                        .setId(acceptableQuest.getId())
//                                        .setType(DtoUtils.convert(acceptableQuest.getCategory()))
//                                        .build())
//                                .setImplementType(DtoUtils.convert(acceptableQuest.getImplementType()))
//                                .setRefId(acceptableQuest.getRefId())
//                                .build())
//                        .build());
//            } else if (domain instanceof EventWatchQuest eventWatchQuest) {
//                log.debug("[QuestRequestHandler] Converting EventWatchQuest: id={}", eventWatchQuest.getId());
//                builder.setQuest(icu.lyt0628.qs.proto.model.quest.v1.Quest.newBuilder()
//                        .setEventWatchQuest(icu.lyt0628.qs.proto.model.quest.v1.EventWatchQuest.newBuilder()
//                                .setBase(QuestBase.newBuilder()
//                                        .setId(eventWatchQuest.getId())
//                                        .setType(DtoUtils.convert(eventWatchQuest.getCategory()))
//                                        .build())
//                                .setStartEventId(eventWatchQuest.getStartEventId())
//                                .setEndEventId(eventWatchQuest.getEndEventId())
//                                .build())
//                        .build());
//            } else {
//                log.warn("[QuestRequestHandler] Unknown quest type: {}", domain.getClass().getName());
//            }
//            return builder;
//        }
//    }
//}