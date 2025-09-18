package icu.lyt0628.qs.domain;

import icu.lyt0628.qs.core.world.components.ObjectBehaviourBase;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 实体表示作为组件实现
 */
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Data
public class GameEntity extends ObjectBehaviourBase  {
    private String entityId;
    private String entityRid;
    private String entityType;
}
