package icu.lyt0628.qs.model.player;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/**
 * 玩家某一个对话的状态.暂且把对话当作是原子节点
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table
public class DialogState {
    @Id
    private Long id;
    private String playerId;
    private String dialogId;
    /**
     * JSONB 存储的对话节点历史，线性的
     */
    private String history;
}
