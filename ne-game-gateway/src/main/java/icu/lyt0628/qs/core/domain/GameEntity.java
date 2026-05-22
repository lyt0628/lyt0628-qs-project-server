package icu.lyt0628.qs.core.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import top.kzre.neframework.engine.ObjectBehaviourBase;

/**
 * 实体表示作为组件实现.
 * TODOx 使用接口表示，实现放到 spawn 包中隔离。之后整体结构想往C#那里趋近，那边的布局隔离比较好
 * 没必要，服务器组织和客户端不一样是正常的. 服务器管好资源层级比管好隔离性更关键
 */
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Data
public class GameEntity extends ObjectBehaviourBase  {
    private String entityId;
    private String entityRid;
    private String entityType;
}