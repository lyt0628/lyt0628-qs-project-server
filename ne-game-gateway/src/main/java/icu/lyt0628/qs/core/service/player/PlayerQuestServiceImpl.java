package icu.lyt0628.qs.core.service.player;

import icu.lyt0628.qs.api.event_ack.GameEventFacade;
import icu.lyt0628.qs.core.domain.reward.RewardCollection;
import icu.lyt0628.qs.core.domain.reward.RewardCollectionImpl;
import icu.lyt0628.qs.core.domain.reward.RewardImpl;
import icu.lyt0628.qs.core.model.QuestSnapshot;
import icu.lyt0628.qs.core.service.RewardService;
import icu.lyt0628.qs.core.service.player.story.PlayerChapterService;
import icu.lyt0628.qs.core.service.player.story.PlayerEventService;
import icu.lyt0628.qs.core.service.quest.QuestQueryService;
import icu.lyt0628.qs.model.player.PlayerQuestState;
import icu.lyt0628.qs.model.player.QuestObjectiveProgress;
import icu.lyt0628.qs.model.quest.*;
import icu.lyt0628.qs.model.reward.Reward;
import icu.lyt0628.qs.repo.PlayerQuestStateRepo;
import org.apache.commons.lang3.NotImplementedException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.neframework.core.Entity;
import top.kzre.negame.gateway.util.ClientEntityUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class PlayerQuestServiceImpl implements PlayerQuestLifecyclesService,
        PlayerQuestQueryService,
        PlayerDailyQuestService {

    private final PlayerQuestStateRepo playerQuestStateRepo;
    private final PlayerEventService playerEventService;
    private final PlayerChapterService playerChapterService;
    private final RewardService rewardService;
    private final QuestQueryService questQueryService;


    public PlayerQuestServiceImpl(
            PlayerQuestStateRepo playerQuestStateRepo,
            PlayerEventService playerEventService,
            PlayerChapterService playerChapterService,
            RewardService rewardService,
            QuestQueryService questQueryService) {
        this.playerQuestStateRepo = playerQuestStateRepo;
        this.playerEventService = playerEventService;
        this.playerChapterService = playerChapterService;
        this.rewardService = rewardService;
        this.questQueryService = questQueryService;
    }

    // ==================== 查询方法（不变） ====================

    @Override
    public Mono<PlayerQuestState> getPlayerQuestState(String playerId, String questId) {

        return playerQuestStateRepo.findByPlayerIdAndQuestId(playerId, questId)
                .switchIfEmpty(Mono.error(new Exception("No such quest state.")));
    }

    @Override
    public Flux<PlayerQuestState> getAllPlayerQuestStates(String playerId) {
        Flux<PlayerQuestState> existingStates = playerQuestStateRepo.findAllByPlayerId(playerId);
        return existingStates.collectList()
                .flatMapMany(existingList ->
                        questQueryService.getAllAcceptableQuests()
                                .filter(quest -> existingList.stream()
                                        .noneMatch(s -> Objects.equals(s.getQuestId(), quest.getId())))
                                .flatMap(quest -> createAcceptablePlayerQuestState(playerId, quest.getId()))
                                .concatWith(Flux.fromIterable(existingList))
                );
    }

    @Override
    public Flux<PlayerQuestState> getAllVisiblePlayerQuestStates(String playerId) {
        return getAllPlayerQuestStates(playerId)
                .filter(state -> state.getState() != QuestState.LOCKED);
    }

    private Mono<PlayerQuestState> getOrCreatePlayerQuestState(String playerId, String questId) {
        return playerQuestStateRepo.findByPlayerIdAndQuestId(playerId, questId)
                .switchIfEmpty(createAcceptablePlayerQuestState(playerId, questId));
    }

    private Mono<PlayerQuestState> createAcceptablePlayerQuestState(String playerId, String questId) {
        return questQueryService.getQuest(questId)
                .flatMap(quest -> {
                    if (quest instanceof AcceptableQuest) {
                        PlayerQuestState state = new PlayerQuestState();
                        state.setPlayerId(playerId);
                        state.setQuestId(questId);
                        state.setState(QuestState.NOT_STARTED);
                        state.setType(QuestTypes.ACCEPTABLE);
                        return playerQuestStateRepo.save(state);
                    }
                    return Mono.error(new IllegalStateException("Quest is not acceptable: " + questId));
                });
    }

    // ==================== 快照方法（不变） ====================

    @Override
    public Mono<QuestSnapshot> getPlayerQuestSnapshot(String playerId, String questId) {
        return getPlayerQuestState(playerId, questId)
                .flatMap(this::buildSnapshot);
    }

    @Override
    public Flux<QuestSnapshot> getAllPlayerQuestSnapshots(String playerId) {
        return getAllPlayerQuestStates(playerId)
                .flatMap(this::buildSnapshot)
                .transform(this::filterQuestSnapshot);
    }

    private Mono<QuestSnapshot> buildSnapshot(PlayerQuestState state) {
        return questQueryService.getQuest(state.getQuestId())
                .flatMap(domainQuest -> Flux.fromIterable(domainQuest.getEventObjectives().keySet())
                        .filterWhen(eventId -> playerEventService.isEventActive(eventId, state.getPlayerId()))
                        .next()
                        .map(eventId -> {
                            QuestSnapshot snapshot = new QuestSnapshot();
                            snapshot.setId(state.getQuestId());
                            snapshot.setPlayerId(state.getPlayerId());
                            snapshot.setState(state.getState());
                            snapshot.setTracked(state.isTracked());
                            snapshot.setType(state.getType());
                            snapshot.setCategory(domainQuest.getCategory());
                            snapshot.setObjectives(domainQuest.getEventObjectives().get(eventId));
                            snapshot.setProgress(state.getObjectiveStates());
                            snapshot.setRewards(domainQuest.getRewards());
                            return snapshot;
                        })
                        .defaultIfEmpty(emptySnapshot(state, domainQuest)));
    }

    private QuestSnapshot emptySnapshot(PlayerQuestState state, Quest domainQuest) {
        QuestSnapshot snapshot = new QuestSnapshot();
        snapshot.setId(state.getQuestId());
        snapshot.setPlayerId(state.getPlayerId());
        snapshot.setState(state.getState());
        snapshot.setTracked(state.isTracked());
        snapshot.setType(state.getType());
        snapshot.setCategory(domainQuest.getCategory());
        snapshot.setObjectives(domainQuest.getEventObjectives().values().stream().findFirst().orElseGet(ArrayList::new));
        snapshot.setProgress(state.getObjectiveStates());
        snapshot.setRewards(domainQuest.getRewards());
        return snapshot;
    }

    private Flux<QuestSnapshot> filterQuestSnapshot(Flux<QuestSnapshot> snapshots) {
        return snapshots.filter(snapshot -> {
            if (snapshot.getState() == QuestState.EXPIRED) return false;
            if (snapshot.getState() == QuestState.CLAIMED && snapshot.getCategory() == QuestCategory.SIDE) {
                Instant lastUpdated = snapshot.getLastUpdated();
                if (lastUpdated != null && lastUpdated.plusSeconds(7 * 24 * 3600).isBefore(Instant.now())) return false;
            }
            if (snapshot.getCategory() == QuestCategory.DAILY &&
                    (snapshot.getState() == QuestState.CLAIMED || snapshot.getState() == QuestState.EXPIRED))
                return false;
            return true;
        });
    }

    // ==================== 生命周期方法（返回更新后状态） ====================

    @Override
    public Mono<PlayerQuestState> acceptQuest(String playerId, String questId) {
        return acceptQuestInternal(playerId, questId, QuestTypes.ACCEPTABLE);
    }

    private Mono<PlayerQuestState> acceptQuestInternal(String playerId, String questId, int questImplType) {
        return questQueryService.getQuest(questId)
                .flatMap(questDefinition -> {
                    // 类型检查
                    if (questImplType == QuestTypes.ACCEPTABLE && !(questDefinition instanceof AcceptableQuest)) {
                        return Mono.error(new IllegalStateException("Quest not acceptable: " + questId));
                    }
                    if (questImplType == QuestTypes.EVENT_WATCH && !(questDefinition instanceof EventWatchQuest)) {
                        return Mono.error(new IllegalStateException("Quest not event watch: " + questId));
                    }
                    return playerQuestStateRepo.findByPlayerIdAndQuestId(playerId, questId)
                            .flatMap(existing -> {
                                if (existing.getState() == QuestState.ACTIVE) {
                                    return Mono.just(existing);
                                }
                                if (existing.getState() == QuestState.COMPLETED) {
                                    return Mono.error(new IllegalStateException("Quest already completed: " + questId));
                                }
                                existing.setState(QuestState.ACTIVE);
                                existing.setType(questImplType);
                                return playerQuestStateRepo.save(existing);
                            })
                            .switchIfEmpty(Mono.defer(() -> {
                                PlayerQuestState newState = new PlayerQuestState();
                                newState.setPlayerId(playerId);
                                newState.setQuestId(questId);
                                newState.setState(QuestState.ACTIVE);
                                newState.setType(questImplType);
                                return playerQuestStateRepo.save(newState);
                            }));
                })
                .then(playerQuestStateRepo.findByPlayerIdAndQuestId(playerId, questId)); // 返回最新状态
    }

    @Override
    public Mono<PlayerQuestState> triggerEventQuest(Entity client, String playerId, String questId) {
        GameEventFacade eventFacade = ClientEntityUtils.getEventFacade(client);
        return acceptQuestInternal(playerId, questId, QuestTypes.EVENT_WATCH)
                .flatMap(state -> Mono.error(new NotImplementedException())
//                        eventFacade.send(QuestStateSyncEvent.create(state))
                        .then(Mono.just(state)));
    }

    @Override
    public Mono<PlayerQuestState> abandonQuest(String playerId, String questId) {
        return playerQuestStateRepo.findByPlayerIdAndQuestId(playerId, questId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Quest state not found: " + questId)))
                .flatMap(state -> {
                    if (state.getState() != QuestState.ACTIVE) {
                        return Mono.error(new IllegalStateException("Quest not active, cannot abandon"));
                    }
                    return playerQuestStateRepo.delete(state)
                            .then(Mono.just(state)); // 返回删除前的状态（可标记为 FAILED 等）
                })
                .map(abandoned -> {
                    abandoned.setState(QuestState.FAILED); // 或者自定义 ABANDONED 状态
                    return abandoned;
                });
    }

    @Override
    public Mono<PlayerQuestState> claimReward(Entity client, String playerId, String questId) {
        return getPlayerQuestState(playerId, questId)
                .flatMap(state -> {
                    if (state.getState() != QuestState.COMPLETED) {
                        return Mono.error(new IllegalStateException("Quest not completed, cannot claim reward"));
                    }
                    return questQueryService.getQuest(questId)
                            .flatMap(questDefinition -> {
                                List<Reward> modelRewards = questDefinition.getRewards();
                                Mono<Void> rewardMono;
                                if (modelRewards == null || modelRewards.isEmpty()) {
                                    rewardMono = Mono.empty();
                                } else {
                                    List<icu.lyt0628.qs.core.domain.reward.Reward> domainRewards = modelRewards.stream()
                                            .map(r -> new RewardImpl(r.type(), r.amount(), r.refId()))
                                            .collect(Collectors.toList());
                                    RewardCollection rewardCollection = new RewardCollectionImpl(domainRewards);
                                    rewardMono = rewardService.grantReward(client, rewardCollection);
                                }
                                return rewardMono.then(Mono.defer(() -> {
                                    state.setState(QuestState.CLAIMED);
                                    return playerQuestStateRepo.save(state);
                                }));
                            });
                });
    }

//    @Override
//    public Mono<PlayerQuestState> traceQuest(String playerId, String questId) {
//        return playerQuestStateRepo.findByPlayerIdAndQuestId(playerId, questId)
//                .switchIfEmpty(Mono.error(new IllegalArgumentException("Quest state not found: " + questId)))
//                .flatMap(state -> {
//                    state.setTracked(true);
//                    return playerQuestStateRepo.save(state);
//                });
//    }

    @Override
    public Mono<PlayerQuestState> untraceQuest(String playerId, String questId) {
        return playerQuestStateRepo.findByPlayerIdAndQuestId(playerId, questId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Quest state not found: " + questId)))
                .flatMap(state -> {
                    state.setTracked(false);
                    return playerQuestStateRepo.save(state);
                });
    }

    // ==================== 进度更新（不变） ====================

    @Override
    public Mono<Void> updateQuestProgress(Entity client, String playerId, String questId, String objectiveId, int delta) {
        GameEventFacade eventFacade = ClientEntityUtils.getEventFacade(client);

        return playerQuestStateRepo.findByPlayerIdAndQuestId(playerId, questId)
                .filter(state -> state.getState() == QuestState.ACTIVE)
                .switchIfEmpty(Mono.error(new IllegalStateException("Quest not active or not found: " + questId)))
                .flatMap(state ->
                        questQueryService.getQuest(questId).flatMap(quest -> {
                            List<QuestObjectiveProgress> progress = state.getObjectiveStates();
                            boolean found = false;
                            for (int i = 0; i < progress.size(); i++) {
                                QuestObjectiveProgress p = progress.get(i);
                                if (p.objectiveId().equals(objectiveId)) {
                                    progress.set(i, new QuestObjectiveProgress(objectiveId, p.count() + delta));
                                    found = true;
                                    break;
                                }
                            }
                            if (!found) {
                                progress.add(new QuestObjectiveProgress(objectiveId, delta));
                            }
                            return playerQuestStateRepo.save(state);
                        })
                )
                .then(playerQuestStateRepo.findByPlayerIdAndQuestId(playerId, questId))   // 再查一次保证最新
                .flatMap(latestState -> {
                    // 推送同步事件
                    return Mono.error(new NotImplementedException());
//                    return eventFacade.send(QuestStateSyncEvent.create(latestState));
                })
                .then();
    }

    // ==================== 强制完成（不变） ====================

    @Override
    public Mono<Void> completeEventQuest(Entity client, String playerId, String questId) {
        GameEventFacade eventFacade = ClientEntityUtils.getEventFacade(client);
        return questQueryService.getQuest(questId)
                .flatMap(quest -> getPlayerQuestState(playerId, questId)
                                .flatMap(questState -> {
                                    Mono<Boolean> checkMono;
                                    switch (questState.getType()) {
                                        case QuestTypes.EVENT_WATCH -> {
                                            EventWatchQuest eventWatchQuest = (EventWatchQuest) quest;
                                            String endEventId = eventWatchQuest.getEndEventId();
                                            checkMono = playerEventService.isEventCompleted(playerId, endEventId);
                                        }
                                        case QuestTypes.ACCEPTABLE -> {
                                            AcceptableQuest acceptableQuest = (AcceptableQuest) quest;
                                            AcceptableQuestImplementType implementType = acceptableQuest.getImplementType();
                                            String refId = acceptableQuest.getRefId();
                                            if (implementType == AcceptableQuestImplementType.EVENT) {
                                                checkMono = playerEventService.isEventCompleted(playerId, refId);
                                            } else if (implementType == AcceptableQuestImplementType.CHAPTER) {
                                                checkMono = playerChapterService.isChapterCompleted(playerId, refId);
                                            } else {
                                                throw new NotImplementedException();
                                            }
                                        }
                                        default -> throw new NotImplementedException();
                                    }
                                    return checkMono.flatMap(canComplete -> {
                                        if (canComplete) {
                                            questState.setState(QuestState.COMPLETED);
                                            return playerQuestStateRepo.save(questState)
                                                    .flatMap(latestState -> {
                                                        // 推送同步事件
                                                        return Mono.error(new NotImplementedException());
//                                                return eventFacade.send(QuestStateSyncEvent.create(latestState));
                                                    });
                                        }
                                        return Mono.empty();
                                    });
                                })

                );
    }

    // 日常刷新暂不实现
}