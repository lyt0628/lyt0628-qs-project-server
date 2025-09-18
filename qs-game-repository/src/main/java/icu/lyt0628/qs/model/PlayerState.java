package icu.lyt0628.qs.model;

import icu.lyt0628.qs.model.math.Quaternion;
import icu.lyt0628.qs.model.math.Transform;
import icu.lyt0628.qs.model.math.Vector3;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 玩家的实时状态, 储存在 MongoDB， 无需并发的强一致性.
 * 这个是专门为 Player 持久化设计的实体类， domain 不应该直接接触到它
 * Character 维持了它的位置后，玩家还训词维持位置吗.
 * 需要，说不定我们什么时候需要支持多角色呢
 *
 * 玩家状态对常用的全局状态做一个缓存记录
 */
@Document
@Data
@AllArgsConstructor
public class PlayerState {
    /**
     * 和玩家是 1..1  的关系，就直接用playerId 当做id
     */
    @Id
    private String playerId;
    private Transform transform;
}
