package icu.lyt0628.qs.model.player;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

/**
 * 玩家章节进度状态，
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document
public class PlayerChapterState {
    @Id
    private String id;

    private String playerId;

    private String chapterId;

    /**
     * 当前的执行到的事件id
     */
    private String current;
    /**
     * 章节是否已经完成
     */
    private boolean completed;

    /**
     * 故事线的历史进度, 存储的是，经历过的事件
     */
    private List<String> history = new ArrayList<>();
}