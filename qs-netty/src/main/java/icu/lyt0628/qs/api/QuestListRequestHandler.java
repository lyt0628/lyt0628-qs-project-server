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
//import icu.lyt0628.qs.proto.model.quest.v1.QuestList;
//import icu.lyt0628.qs.proto.model.quest.v1.Reward;
//import org.springframework.stereotype.Controller;
//import reactor.core.publisher.Flux;
//import reactor.core.publisher.Mono;
//
//import java.util.List;
//
/// **
// * 请求一系列任务数据
// */
//@Controller
//public class QuestListRequestHandler implements RequestHandler<List<String>, List<Quest>> {
//
//    private final QuestQueryService questQueryService;
//
//    public QuestListRequestHandler(QuestQueryService questQueryService) {
//        this.questQuesryService = questQueryService;
//    }
//
//    @SuppressWarnings("unchecked")
//    @Override
//    public Mono<List<Quest>> handle(Object domain, RequestContext requestContext, ResponseContext responseContext) {
//        List<String> questIds = (List<String>) domain;
//        return Flux.fromIterable(questIds)
//                .flatMap(questQueryService::getQuest)
//                .collectList();
//    }
//
//
//    private static final QuestListRequestHandlerMessageConvertor convertor = new QuestListRequestHandlerMessageConvertor();
//    @Override
//    public GameMessageConvertor<List<String>, List<Quest>> getConvertor() {
//        return convertor;
//    }
//
//    private static class QuestListRequestHandlerMessageConvertor implements GameMessageConvertor<List<String>, List<Quest>>
//    {
//
//        @Override
//        public List<String> convert(GameReq gameReq) {
//            return gameReq.getReferencesList().stream().toList();
//        }
//
//        @SuppressWarnings("unchecked")
//        @Override
//        public GameResp.Builder convert(GameResp.Builder builder, Object domain) {
//            List<Quest> data = (List<Quest>) domain;
//
//            return builder.setQuestList(QuestList.newBuilder()
//                            .addAllQuests(data.stream()
//                                    .map(quest -> {
//                                        QuestBase questBase = QuestBase.newBuilder()
//                                                .setId(quest.getId())
//                                                .setType(DtoUtils.convert(quest.getCategory()))
//                                                .addAllRewards(quest.getRewards().stream()
//                                                        .map(reward -> Reward.newBuilder()
//                                                                .setType(DtoUtils.convert(reward.type()))
//                                                                .setRefId(reward.refId())
//                                                                .setAmount(reward.amount())
//                                                                .build()).toList())
//                                                .build();
//                                        if(quest instanceof AcceptableQuest acceptableQuest){
//                                            return icu.lyt0628.qs.proto.model.quest.v1.Quest.newBuilder()
//                                                    .setAcceptableQuest(icu.lyt0628.qs.proto.model.quest.v1.AcceptableQuest.newBuilder()
//                                                            .setBase(questBase)
//                                                            .setImplementType(DtoUtils.convert(acceptableQuest.getImplementType()))
//                                                            .setRefId(acceptableQuest.getRefId())
//                                                            .build())
//                                                    .build();
//                                        }else if(quest instanceof EventWatchQuest eventWatchQuest){
//                                            return icu.lyt0628.qs.proto.model.quest.v1.Quest.newBuilder()
//                                                    .setEventWatchQuest(icu.lyt0628.qs.proto.model.quest.v1.EventWatchQuest.newBuilder()
//                                                            .setBase(questBase)
//                                                            .setStartEventId(eventWatchQuest.getStartEventId())
//                                                            .setEndEventId(eventWatchQuest.getEndEventId())
//                                                            .build())
//                                                    .build();
//                                        }
//                                        throw new RuntimeException();
//                                    }).toList())
//                    .build());
//        }
//    }
//}
