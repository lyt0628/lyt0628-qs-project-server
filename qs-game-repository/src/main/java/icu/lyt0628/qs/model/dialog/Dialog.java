package icu.lyt0628.qs.model.dialog;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Table;

import java.util.LinkedList;
import java.util.List;

/**
 * 管理上级对话
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table
public class Dialog {
    /**
     * 数据库生成的唯一Id.仅用于数据库中储存使用。
     * 我们需要对对话进行统计，因此需要比较严格的事务统筹到表中的资源才能被统计好
     */
    @Id
    private Long id;
    /**
     * 带有实际意义的资源Id， 是我们在游戏世界中使用的真正Id.
     */
    private String rid;
    /**
     * 根对话节点 Id
     */
    private String rootNodeId;
    @Transient
    private transient List<DialogNode> dialogNodes = new LinkedList<>();

    // 固定相机机位
}
