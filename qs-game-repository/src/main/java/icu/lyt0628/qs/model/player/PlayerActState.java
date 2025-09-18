package icu.lyt0628.qs.model.player;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

/**
 * 玩家故事，幕进度状态
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document
public class PlayerActState {
    /**
     * 数据库id，分库下唯一
     */
    @Id
    private String id;

    /**
     * 玩家id，全局唯一
     */
    private String playerId;
    /**
     * 幕id, 幕之间是有序的
     */
    private String actId;
    /**
     * 幕是否已经完成
     */
    private boolean completed;
    /**
     * 历史完成的章节进度
     */
    private List<String> history;
    /**
     * 当前执行到的章节id
     */
    private String current;
}
