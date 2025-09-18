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
 * 玩家故事线进度，事件状态。事件是原子的，要么完成，要么没进行
 *
 * 直到有必要，不为Model类定义接口.
 * 先不考虑版本的问题
 * 局部的状态用 Long 类型表达就好
 * 全局 id 再用UUID
 *
 * 故事线更新快，使用消息队列缓冲写入数据库
 * 只有核心资产使用 PostgreSQL 存储，其他都用MongoDB
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document
public class PlayerEventState {
    @Id
    private String id;
    private String eventId;

    /**
     * 玩家Id，玩家id也是资产，用固定命名格式管理（需要分布式下的一致性）
     */
    private String playerId;

    /**
     * 事件是否完成。 事件是原子的，玩家要么完成它，还没开始它。
     * 事件的内部状态在内存储存，玩家一旦下线就会丢失事件进度
     */
    private boolean completed;
    /**
     * 故事点的历史，储存为一组边
     */
    private List<Pair<String, String>> history = new ArrayList<>();
}
