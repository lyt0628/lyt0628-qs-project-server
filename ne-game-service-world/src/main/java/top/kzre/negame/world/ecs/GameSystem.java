package top.kzre.negame.world.ecs;

import top.kzre.neframework.engine.GameWorld;

/**
 * 世界服务内的游戏系统接口。
 * 每个系统负责处理特定组件组合的实体逻辑，由 WorldSystemManager 驱动。
 * <br>
 * 需要物理/碰撞/Transform/引擎回调 → ObjectBehaviour
 * 需要高频组合查询或纯数据 → EcsComponent
 */
public interface GameSystem {

    /**
     * 系统初始化，在注册到 WorldSystemManager 后立即调用。
     *
     * @param manager 系统管理器，提供查询、组件操作等功能
     * @param world   所属游戏世界
     */
    default void init(WorldSystemManager manager, GameWorld world) {
    }

    /**
     * 每帧更新，在主线程中调用。
     *
     * @param deltaTime 距离上一帧的时间（秒）
     */
    void update(float deltaTime);

    /**
     * 系统销毁前调用，用于清理资源。
     */
    default void destroy() {
    }

    /**
     * 是否启用该系统。未启用的系统不会被更新。
     */
    boolean isEnabled();

    /**
     * 设置启用状态。
     */
    void setEnabled(boolean enabled);
}