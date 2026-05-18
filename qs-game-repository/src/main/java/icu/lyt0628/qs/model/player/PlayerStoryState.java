package icu.lyt0628.qs.model.player;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

/***
 * 故事线没有明确的完成，只是遍历到故事线结尾后，
 * 世界就不再受故事线控制而已，
 * 记录节点，用来记录玩家的游玩历史。实际上还没什么用
 * 直接使用 PlayerStoryContext 就行了
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document
@Deprecated(forRemoval = true)
public class PlayerStoryState {
    @Id
    private String id;
    private String playerId;
    private String storyId;
    /**
     * 已经完成的 act 进度
     */
    private List<String> history;
    /**
     * 当前正在执行的 act id
     */
    private String current;
}