package icu.lyt0628.qs.core.domain.quest;

import icu.lyt0628.qs.model.quest.QuestCategory;
import icu.lyt0628.qs.model.quest.QuestObjective;
import icu.lyt0628.qs.model.reward.Reward;

import java.util.List;

public class DefaultQuest extends AbstractQuest {
    public DefaultQuest(String id, QuestCategory category, List<QuestObjective> objectives, List<Reward> rewards, String[] prerequisiteQuests) {
        super(id, category, objectives, rewards, prerequisiteQuests);
    }
}
