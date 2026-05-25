package icu.lyt0628.qs.model.quest;


import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@EqualsAndHashCode(callSuper = true)
@Data
@ToString
public class AcceptableQuest extends Quest {
    private AcceptableQuestImplementType implementType;
    /**
     * 对应故事层级的id
     */
    private String refId;
    // 先完成日常任务，这是标准的可接受任务
}
