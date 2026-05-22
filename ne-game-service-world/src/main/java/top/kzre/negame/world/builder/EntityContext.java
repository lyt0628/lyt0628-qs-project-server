package top.kzre.negame.world.builder;


import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector3;
import top.kzre.neframework.engine.GameWorld;

/**
 * 实体创建上下文，包含构建一个实体所需的所有运行时数据。
 * 由 SpawnService 或业务逻辑填充，传递给 EntityBuilder。
 */
public record EntityContext(
        /** 业务实体唯一标识 */
        String entityId,
        /** 业务实体配置ID（如“goblin_01”） */
        String entityRid,
        /** 实体类型（用于分发到正确的 Builder） */
        String entityType,
        /** 目标游戏世界 */
        GameWorld world,
        /** 预制体路径或ID */
        String prefabPath,
        /** 初始位置 */
        Vector3 position,
        /** 初始旋转 */
        Quaternion rotation
) {
    /**
     * 便捷工厂：用于快速创建上下文（类型和配置ID有时相同）。
     */
    public static EntityContext of(String entityId, String entityRid, String entityType,
                                   GameWorld world, String prefabPath,
                                   Vector3 position, Quaternion rotation) {
        return new EntityContext(entityId, entityRid, entityType, world, prefabPath, position, rotation);
    }
}