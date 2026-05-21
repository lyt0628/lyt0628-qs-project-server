//package icu.lyt0628.qs.core.service.quest;
//
//import icu.lyt0628.qs.core.model.QuestSnapshot;
//import icu.lyt0628.qs.repo.DailyQuestRepo;
//import icu.lyt0628.qs.repo.PlayerDailyQuestStateRepo;
//import org.springframework.stereotype.Service;
//import reactor.core.publisher.Flux;
//import reactor.core.publisher.Mono;
//
//@Service
//public class PlayerDailyQuestServiceImpl implements PlayerDailyQuestService {
//    /**
//     * 日常任务数 4
//     */
//    private static final int DAILY_QUEST_COUNT = 4;
//    private final DailyQuestRepo dailyQuestRepo;
//    private final PlayerDailyQuestStateRepo playerDailyQuestStateRepo;
//    private final PlayerQuestLifecycleService playerQuestLifecycleService;
//
//    public PlayerDailyQuestServiceImpl(DailyQuestRepo dailyQuestRepo, PlayerDailyQuestStateRepo playerDailyQuestStateRepo, PlayerQuestLifecycleService playerQuestLifecycleService) {
//        this.dailyQuestRepo = dailyQuestRepo;
//        this.playerDailyQuestStateRepo = playerDailyQuestStateRepo;
//        this.playerQuestLifecycleService = playerQuestLifecycleService;
//    }
//
//    /**
//     * 检查时间是否有合适的4个。
//     * 如果没有就刷新任务。
//     */
//    @Override
//    public Flux<QuestSnapshot> getCurrentDailyQuestSnapshot() {
//        return null;
//    }
//
//    /**
//     * 刷新日常任务，返回新任务的快照
//     */
//    private Flux<QuestSnapshot> refreshDailyQuest(){
//        dailyQuestRepo.findAll()
//                /// TODO 过滤
//                .collectList()
//                .flatMap(dailyQuests -> {
//                    // 选择 4 个任务,创建为Not_Started任务
//                    return Mono.empty();
//                });
//        return null;
//    }
//
//    /**
//     * 清除旧的日常任务数据
//     */
//    private Mono<Void> clearDailyQuests(String playerId){
//        Flux<Void> resetPlayerQuestState = playerDailyQuestStateRepo.findAllByPlayerId(playerId)
//                .flatMap(playerDailyQuestState -> {
//                    String questId = playerDailyQuestState.getQuestId();
//                    // 删除任务状态
//                    return playerQuestLifecycleService.resetQuest(playerId, questId);
//                });
//
//        return resetPlayerQuestState
//                .then(playerDailyQuestStateRepo.deleteAllByPlayerId(playerId));
//    }
//}
