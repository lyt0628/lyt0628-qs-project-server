package icu.lyt0628.qs.core.client.ecs;

/**
 * ECS 系统接口。
 * 系统负责处理具有特定组件组合的实体逻辑，由 GameSystemManager 驱动生命周期。
 * <p>
 * System 主要工作方式有两个 事件 和 生命周期。
 */
public interface GameSystem {

    /**
     * 系统初始化，在注册到 GameSystemManager 后调用一次。
     *
     * @param manager 系统管理器，可用于查询实体、组件等
     */
    void init(GameSystemManager manager);

    /**
     * 系统每帧更新。
     *
     * @param deltaTime 距离上一帧的时间间隔（秒）
     */
    void update(float deltaTime);

    /**
     * 系统销毁时调用，用于清理资源。
     */
    void destroy();

    /**
     * 是否启用该系统。
     *
     * @return true 表示启用，false 表示跳过更新
     */
    boolean isEnabled();

    /**
     * 设置系统启用状态。
     *
     * @param enabled 是否启用
     */
    void setEnabled(boolean enabled);
}