package icu.lyt0628.qs.core.domain.quest;

import icu.lyt0628.qs.model.player.QuestObjectiveProgress;
import icu.lyt0628.qs.model.quest.QuestCategory;
import icu.lyt0628.qs.model.quest.QuestObjective;
import icu.lyt0628.qs.model.quest.QuestState;
import icu.lyt0628.qs.model.reward.Reward;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public abstract class AbstractQuest implements Quest{
    protected final String id;
    protected final QuestCategory category;
    protected final List<QuestObjective> objectives;
    protected final List<Reward> rewards;
    protected final String[] prerequisiteQuests;

    protected QuestState state = QuestState.LOCKED;
    protected boolean isTracing = false;
    protected final List<QuestObjectiveProgress> progress = new ArrayList<>();

    public AbstractQuest(String id, QuestCategory category, List<QuestObjective> objectives, List<Reward> rewards, String[] prerequisiteQuests) {
        this.id = id;
        this.category = category;
        this.objectives = List.copyOf(objectives);
        this.rewards = List.copyOf(rewards);
        this.prerequisiteQuests = prerequisiteQuests.clone();
        objectives.forEach(obj -> progress.add(new QuestObjectiveProgress(obj.objectiveId(), 0)));
    }

    @Override
    public void updateQuestObjective(String objectiveId, int delta) {
        for (QuestObjectiveProgress p : progress) {
            if (p.objectiveId().equals(objectiveId)) {
                int newCount = p.count() + delta;
                progress.set(progress.indexOf(p), new QuestObjectiveProgress(objectiveId, newCount));
                break;
            }
        }
        // 检查是否已完成所有目标
        if (isAllObjectivesCompleted() && state == QuestState.ACTIVE) {
            state = QuestState.COMPLETED;
        }
    }

    @Override
    public boolean isAllObjectivesCompleted() {
        for (QuestObjective obj : objectives) {
            QuestObjectiveProgress prog = progress.stream()
                    .filter(p -> p.objectiveId().equals(obj.objectiveId()))
                    .findFirst().orElse(null);
            if (prog == null || prog.count() < obj.targetCount()) return false;
        }
        return true;
    }
}
