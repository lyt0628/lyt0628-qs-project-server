package icu.lyt0628.qs.model.quest;


import java.util.List;

/**
 * 任务目标
 */
public record QuestObjective(
        String objectiveId,
        QuestObjectiveType type,
        String targetId,
        List<String> targetIds,
        int targetCount
) {
}
