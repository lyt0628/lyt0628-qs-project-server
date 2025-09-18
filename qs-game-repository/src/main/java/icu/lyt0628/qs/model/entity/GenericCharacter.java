package icu.lyt0628.qs.model.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * 具体实体领域的配置
 */
@Data
@Document
public class GenericCharacter {
    /**
     * 实体id
     */
    @Id
    private String entityId;

    /**
     * 角色持有的武器实例 id.
     */
    private String weaponId;
    /**
     * GenericCharacter 是否有战斗能力，是否装配 Combater 数据组件
     */
    private boolean isCombater;

    /**
     * 角色是否是 游戏Ai，如果是游戏Ai， 就添加 S2C 的角色命令同步控制器，否则就是
     * 简单的服务器角色控制器
     */
    private boolean isAgent;

}
