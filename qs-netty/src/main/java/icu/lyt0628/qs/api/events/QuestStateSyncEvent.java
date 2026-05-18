package icu.lyt0628.qs.api.events;

import icu.lyt0628.qs.api.event_ack.GameEvent;
import icu.lyt0628.qs.api.event_ack.GameEventMessageConvertor;
import icu.lyt0628.qs.constant.MessagePaths;
import icu.lyt0628.qs.model.player.PlayerQuestState;
import icu.lyt0628.qs.model.player.QuestObjectiveProgress;
import icu.lyt0628.qs.model.quest.QuestState;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import icu.lyt0628.qs.proto.msg.v1.ScPlayerQuestActionResult;
import lombok.Data;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

/**
 * 任务状态同步事件，服务端主动推送至客户端。
 * 携带更新后的 PlayerQuestState，包含状态、追踪标记和目标进度。
 */
@Getter
@Slf4j
public class QuestStateSyncEvent implements GameEvent<QuestStateSyncEvent.QuestStateSyncDto, Void> {

    private final QuestStateSyncDto data;

    private static final QuestStateSyncEventMessageConvertor convertor = new QuestStateSyncEventMessageConvertor();

    private QuestStateSyncEvent(QuestStateSyncDto data) {
        this.data = data;
        log.debug("QuestStateSyncEvent created: questId={}, state={}, tracking={}, objCount={}",
                data.getQuestId(), data.getState(), data.isTracking(),
                data.getObjectives() != null ? data.getObjectives().size() : 0);
    }

    /**
     * 根据服务端 PlayerQuestState 领域对象创建事件。
     */
    public static QuestStateSyncEvent create(PlayerQuestState state) {
        QuestStateSyncDto dto = new QuestStateSyncDto();
        dto.setQuestId(state.getQuestId());
        dto.setState(state.getState());
        dto.setTracking(state.isTracked());
        dto.setObjectives(state.getObjectiveStates());
        log.debug("Creating QuestStateSyncEvent from PlayerQuestState: questId={}", state.getQuestId());
        return new QuestStateSyncEvent(dto);
    }

    @Override
    public GameEventMessageConvertor<QuestStateSyncDto, Void> getConvertor() {
        return convertor;
    }

    @Override
    public String getPath() {
        return MessagePaths.SC_QUEST_STATE_SYNC;   // 假设已定义
    }

    @Override
    public boolean hasResponse() {
        return false;
    }

    // ---------- 内部 DTO ----------
    @Data
    public static class QuestStateSyncDto {
        private String questId;
        private QuestState state;
        private boolean isTracking;
        private java.util.List<QuestObjectiveProgress> objectives;
    }

    // ---------- 转换器 ----------
    private static class QuestStateSyncEventMessageConvertor implements GameEventMessageConvertor<QuestStateSyncDto, Void> {

        @Override
        public Void convert(GameReq gameReq) {
            return null;
        }

        @Override
        public GameResp.Builder convert(GameResp.Builder builder, QuestStateSyncDto dto) {
            log.debug("Building GameResp for QuestStateSync: questId={}, state={}", dto.getQuestId(), dto.getState());

            ScPlayerQuestActionResult.Builder resultBuilder = ScPlayerQuestActionResult.newBuilder()
                    .setQuestId(dto.getQuestId())
                    .setState(convertQuestState(dto.getState()))
                    .setIsTracing(dto.isTracking());

            if (dto.getObjectives() != null) {
                for (QuestObjectiveProgress obj : dto.getObjectives()) {
                    resultBuilder.addObjectives(
                            icu.lyt0628.qs.proto.model.quest.v1.QuestObjectiveProgress.newBuilder()
                                    .setObjectiveId(obj.objectiveId())
                                    .setCurrentCount(obj.count())
                                    .build()
                    );
                }
            }

            builder.setScPlayerQuestActionResult(resultBuilder.build());
            return builder;
        }

        private icu.lyt0628.qs.proto.model.player.v1.QuestState convertQuestState(QuestState state) {
            icu.lyt0628.qs.proto.model.player.v1.QuestState proto = switch (state) {
                case LOCKED -> icu.lyt0628.qs.proto.model.player.v1.QuestState.QUEST_STATE_LOCKED;
                case NOT_STARTED -> icu.lyt0628.qs.proto.model.player.v1.QuestState.QUEST_STATE_NOT_STARTED;
                case ACTIVE -> icu.lyt0628.qs.proto.model.player.v1.QuestState.QUEST_STATE_ACTIVE;
                case COMPLETED -> icu.lyt0628.qs.proto.model.player.v1.QuestState.QUEST_STATE_COMPLETED;
                case CLAIMED -> icu.lyt0628.qs.proto.model.player.v1.QuestState.QUEST_STATE_CLAIMED;
                case FAILED -> icu.lyt0628.qs.proto.model.player.v1.QuestState.QUEST_STATE_FAILED;
                case EXPIRED -> icu.lyt0628.qs.proto.model.player.v1.QuestState.QUEST_STATE_EXPIRED;
            };
            log.trace("Converted QuestState: {} -> {}", state, proto);
            return proto;
        }
    }
}