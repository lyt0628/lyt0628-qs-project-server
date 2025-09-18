package icu.lyt0628.qs.model.player;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 玩家故事进度快照,
 * 是要统一记录层级还是分层次记录状态。还是统一记录好，分层次的用来记录细节
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document
public class PlayerStoryContext {
    /**
     * 记录id
     */
    @Id
    private String id;

    /**
     * 玩家id
     */
    private String playerId;
    /**
     * 故事id
     */
    private String storyId;
    /**
     * 当前幕的id
     */
    private String currentAct;
    /**
     * 章节=>章节活动事件的id
     */
    private Map<String, String> activeChapters = new HashMap<>();

}