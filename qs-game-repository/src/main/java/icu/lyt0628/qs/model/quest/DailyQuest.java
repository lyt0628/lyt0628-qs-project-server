package icu.lyt0628.qs.model.quest;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 日常任务池
 */
@Data
@Document
public class DailyQuest {
    @Id
    private String id;
    /**
     * 引用的可接受任务id
     */
    private String questId;

    // 其他约束
}
