package icu.lyt0628.qs.model.player;

import icu.lyt0628.qs.model.quest.QuestState;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Data
@Document
public class PlayerQuestState {
    @Id
    private String id;

    private String playerId;

    private String questId;

    private QuestState state;
    private boolean tracked;
    private List<QuestObjectiveProgress> objectiveStates = new ArrayList<>();
    /**
     * @see icu.lyt0628.qs.model.quest.QuestTypes
     * 冗余存储的任务(实现)类型
     */
    private int type;
}
