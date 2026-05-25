package icu.lyt0628.qs.core.domain.quest;

import icu.lyt0628.qs.model.player.QuestObjectiveProgress;
import icu.lyt0628.qs.model.quest.QuestCategory;
import icu.lyt0628.qs.model.quest.QuestObjective;
import icu.lyt0628.qs.model.quest.QuestState;
import icu.lyt0628.qs.model.reward.Reward;

import java.util.List;

/**
 * 任务聚合根
 */
public interface Quest {
    // 组织方式

    String getId();

    QuestCategory getCategory();

    List<QuestObjective> getObjectives();

    List<Reward> getRewards();

    String[] getPrerequisiteQuests();

    QuestState getState();

    void setState(QuestState state);

    boolean isTracing();

    void setTracing(boolean tracing);

    // 进度管理
    List<QuestObjectiveProgress> getProgress();

    void updateQuestObjective(String objectiveId, int delta);

    // 检查目标是否全部完成
    boolean isAllObjectivesCompleted();
}
