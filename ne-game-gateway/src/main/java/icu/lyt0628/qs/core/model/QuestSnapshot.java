package icu.lyt0628.qs.core.model;

import icu.lyt0628.qs.model.player.QuestObjectiveProgress;
import icu.lyt0628.qs.model.quest.QuestCategory;
import icu.lyt0628.qs.model.quest.QuestObjective;
import icu.lyt0628.qs.model.quest.QuestState;
import icu.lyt0628.qs.model.reward.Reward;
import lombok.Data;

import java.time.Instant;
import java.util.List;

/**
 * 传递给客户端的任务快照模型。
 * 包含任务基础信息、当前状态、目标与进度、奖励以及追踪标识等。
 */
@Data
public class QuestSnapshot {

    /**
     * 任务唯一标识
     */
    private String id;


    /**
     * 任务分类：主线、支线、日常
     */
    private QuestCategory category;

    /**
     * 任务实现类型（对应 QuestTypes 常量）
     */
    private int type;

    /**
     * 当前任务状态
     */
    private QuestState state;

    /**
     * 任务目标定义列表（当前步骤或全部）
     */
    private List<QuestObjective> objectives;

    /**
     * 各目标当前进度
     */
    private List<QuestObjectiveProgress> progress;

    /**
     * 任务奖励列表
     */
    private List<Reward> rewards;

    /**
     * 是否被玩家追踪
     */
    private boolean tracked;

    /**
     * 玩家ID
     */
    private String playerId;

    /**
     * 任务状态最后更新时间（用于过期/过滤逻辑）
     */
    private Instant lastUpdated;
}