package icu.lyt0628.qs.model.quest;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString
public class EventWatchQuest extends Quest {
    /**
     * 启动事件id，当进入该事件时候，任务开始，观察该任务后续
     */
    private String startEventId;
    /**
     * 结束事件id，当该事件完成时候，任务完成
     */
    private String endEventId;
}
