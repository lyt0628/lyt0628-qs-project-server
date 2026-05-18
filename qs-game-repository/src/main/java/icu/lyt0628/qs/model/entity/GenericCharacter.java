package icu.lyt0628.qs.model.entity;

import icu.lyt0628.qs.model.character.Talent;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 具体实体领域的配置
 * TODO 转变为 model=>instance 的模式。这里存的是实例
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Document
public class GenericCharacter extends EntityComponent {
    /**
     * 所属玩家 id, 如果玩家id 为 null，表示这个 角色是 脚本控制的。
     */
    @Deprecated
    private String playerId;

    /**
     * 角色持有的武器实例 id.
     * 如果是玩家角色，不持有这个
     */
    @Deprecated
    private String weaponId;

    /**
     * 角色是否是 游戏Ai，如果是游戏Ai， 就添加 S2C 的角色命令同步控制器，否则就是
     * 简单的服务器角色控制器
     */
    @Deprecated
    private boolean isAgent;

    /**
     * 当前角色id，用于查询战斗数据
     */
    private String characterId;
    /**
     * 等级.这个是实例配置
     */
    private Integer level;

    /**
     * 控制脚本路径
     */
    private String script;

    /**
     * 经验值
     */
    @Deprecated
    private Integer exp;

    /**
     * 天赋点
     */
    @Deprecated
    private Talent talent;

    /**
     * GenericCharacter 是否有战斗能力，是否装配 Combater 数据组件
     */
    @Deprecated
    private boolean isCombater;
}
