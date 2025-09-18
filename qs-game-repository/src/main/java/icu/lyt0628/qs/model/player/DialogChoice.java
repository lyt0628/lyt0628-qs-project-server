package icu.lyt0628.qs.model.player;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/**
 * 记录玩家某一次对话选择
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table
public class DialogChoice {
    @Id
    private Long id;
    private String playerId;
    private String dialogId;
    /**
     * 对话节点 id
     */
    private String nodeId;
    private String optionId;
}
