package icu.lyt0628.qs.model.player;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/**
 * 玩家需要严格的一致性，因此使用 关系型数据库存储
 *
 * 一般来说，内容级别的数据放MongoDB， 顶级引用数据放 PostgreSQL
 */
@Data
@AllArgsConstructor
@Table
public class Player {
    @Id
    private String id;
}