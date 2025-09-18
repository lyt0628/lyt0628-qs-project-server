package icu.lyt0628.qs.model.player;

import icu.lyt0628.qs.model.util.Pair;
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
    /**
     * 玩家Id，玩家id也是资产，用固定命名格式管理（需要分布式下的一致性）
     */
    private String playerId;
    /**
     * 这种id，使用自定义的格式命名
     */
    private String chapterId;
    /**
     * 章节是否已经完成
     */
    private boolean completed;

    /**
     * 故事线的历史进度, 存储的是，一系列的边，最终结合 Chapters 的数据可以
     * 重组成 DAG
     */
    private List<Pair<String, String>> history = new ArrayList<>();
}