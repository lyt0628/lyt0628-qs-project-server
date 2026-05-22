package top.kzre.negame.world.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import top.kzre.neframework.engine.ObjectBehaviourBase;

/**
 * 业务实体标识组件，仅携带实体业务ID。
 * 注册/注销由 EntitySpawnManager 负责，不在组件生命周期中执行。
 */
@Data
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Entity extends ObjectBehaviourBase {
    private String entityId;
    private String entityRid;
    private String entityType;
}