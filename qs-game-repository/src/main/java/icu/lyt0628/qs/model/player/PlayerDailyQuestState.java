package icu.lyt0628.qs.model.player;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * 玩家日常任务状态
 */
@Document
@Data
public class PlayerDailyQuestState {
    @Id
    private String id;
    private String playerId;
    /**
     * 日常任务配置id
     *
     * @see icu.lyt0628.qs.model.quest.DailyQuest
     */
    private String dailyQuestId;
    /**
     * 具体任务引用id
     */
    private String questId;
    private Instant assignedDate;
}
